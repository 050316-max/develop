package com.campus.lab.config;

import com.campus.lab.common.DbException;
import com.campus.lab.common.Row;

import javax.naming.InitialContext;
import javax.sql.DataSource;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 数据库访问入口。
 *
 * <p>三个关注点：</p>
 * <ol>
 *   <li>连接来源：优先 -Dlabdb.url（MySQL / H2 均可），其次 JNDI
 *       <code>java:comp/env/jdbc/labdb</code>，最后回落到 Tomcat 目录下的 H2 文件库。</li>
 *   <li>连接池：手写的小型池（最大 8 个物理连接），够本系统的并发量，
 *       同时演示连接复用、超时等待与归还。</li>
 *   <li>查询辅助：所有 SQL 一律走 PreparedStatement 占位符，从根上避免 SQL 注入。</li>
 * </ol>
 */
public final class Db {

    private static final int MAX_POOL = 8;
    private static final BlockingQueue<Connection> IDLE = new LinkedBlockingQueue<>();
    private static final Semaphore PERMITS = new Semaphore(MAX_POOL, true);
    private static final AtomicInteger OPENED = new AtomicInteger();

    private static volatile boolean closed;
    private static String jdbcUrl = "";
    private static String dbUser = "sa";
    private static String dbPassword = "";
    private static DataSource jndiDs;

    private Db() {
    }

    /** 事务体：拿到连接后自行执行多条语句，异常即回滚。 */
    @FunctionalInterface
    public interface TxBody<T> {
        T run(Connection c) throws SQLException;
    }

    // ------------------------------------------------------------------ 初始化

    public static synchronized void init() {
        if (jdbcUrl.isEmpty() && jndiDs == null) {
            String url = System.getProperty("labdb.url");
            String user = System.getProperty("labdb.user");
            String pwd = System.getProperty("labdb.password");

            if (url == null || url.isBlank()) {
                try {
                    Object ds = new InitialContext().lookup("java:comp/env/jdbc/labdb");
                    if (ds instanceof DataSource dataSource) {
                        jndiDs = dataSource;
                    }
                } catch (Exception ignored) {
                    // 没配 JNDI 资源是正常情况，继续走内置 H2
                }
            }

            if (jndiDs == null) {
                if (url == null || url.isBlank()) {
                    url = defaultH2Url();
                    user = "sa";
                    pwd = "";
                }
                jdbcUrl = url;
                if (user != null && !user.isBlank()) {
                    dbUser = user;
                }
                dbPassword = pwd == null ? "" : pwd;
                prepareH2Directory(jdbcUrl);
                loadDriver(jdbcUrl);
            }
        }
        closed = false;
    }

    private static String defaultH2Url() {
        String base = System.getProperty("catalina.base");
        if (base == null || base.isBlank()) {
            base = System.getProperty("user.dir");
        }
        String dir = base.replace('\\', '/') + "/labkb-data/labkb";
        return "jdbc:h2:file:" + dir + ";MODE=MySQL;DB_CLOSE_ON_EXIT=FALSE;AUTO_SERVER=FALSE";
    }

    private static void prepareH2Directory(String url) {
        if (!url.startsWith("jdbc:h2:file:")) {
            return;
        }
        try {
            String path = url.substring("jdbc:h2:file:".length());
            int semi = path.indexOf(';');
            if (semi >= 0) {
                path = path.substring(0, semi);
            }
            java.io.File f = new java.io.File(path);
            java.io.File parent = f.getParentFile();
            if (parent != null && !parent.exists()) {
                //noinspection ResultOfMethodCallIgnored
                parent.mkdirs();
            }
        } catch (RuntimeException ignored) {
            // 目录建不出来时交给驱动自己报错
        }
    }

    private static void loadDriver(String url) {
        try {
            if (url.contains("mysql")) {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } else if (url.contains("h2")) {
                Class.forName("org.h2.Driver");
            }
        } catch (ClassNotFoundException e) {
            throw new DbException("缺少 JDBC 驱动：" + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ 连接池

    public static Connection borrow() {
        if (closed) {
            throw new DbException("连接池已关闭");
        }
        while (true) {
            Connection idleConn = IDLE.poll();
            if (idleConn != null) {
                try {
                    if (!idleConn.isClosed()) {
                        return wrap(idleConn);
                    }
                } catch (SQLException ignored) {
                    // 坏连接直接丢弃
                }
                PERMITS.release();
                continue;
            }
            if (PERMITS.tryAcquire()) {
                try {
                    return wrap(open());
                } catch (SQLException e) {
                    PERMITS.release();
                    throw new DbException("获取数据库连接失败：" + e.getMessage(), e);
                }
            }
            try {
                Connection waited = IDLE.poll(10, TimeUnit.SECONDS);
                if (waited == null) {
                    throw new DbException("数据库繁忙，请稍后重试");
                }
                if (!waited.isClosed()) {
                    return wrap(waited);
                }
                PERMITS.release();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new DbException("获取数据库连接被中断");
            } catch (SQLException e) {
                PERMITS.release();
                throw new DbException("连接校验失败：" + e.getMessage(), e);
            }
        }
    }

    private static Connection open() throws SQLException {
        Connection c;
        if (jndiDs != null) {
            c = jndiDs.getConnection();
        } else {
            c = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword);
        }
        c.setAutoCommit(true);
        OPENED.incrementAndGet();
        return c;
    }

    /**
     * 用动态代理包装真实连接：调用 close() 时归还到池而不是真正关闭，
     * 这样上层可以放心用 try-with-resources。
     */
    private static Connection wrap(Connection real) {
        return (Connection) Proxy.newProxyInstance(
                Db.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "close" -> {
                            release(real);
                            return null;
                        }
                        case "isClosed" -> {
                            return closed || real.isClosed();
                        }
                        case "equals" -> {
                            return proxy == args[0];
                        }
                        case "hashCode" -> {
                            return System.identityHashCode(proxy);
                        }
                        case "toString" -> {
                            return "PooledConnection(" + real + ")";
                        }
                        default -> {
                            try {
                                return method.invoke(real, args);
                            } catch (InvocationTargetException e) {
                                throw e.getCause();
                            }
                        }
                    }
                });
    }

    private static void release(Connection c) {
        if (c == null) {
            return;
        }
        if (closed) {
            closePhysical(c);
            return;
        }
        try {
            if (c.isClosed()) {
                PERMITS.release();
                return;
            }
            if (!c.getAutoCommit()) {
                c.rollback();
                c.setAutoCommit(true);
            }
            if (!IDLE.offer(c)) {
                closePhysical(c);
            }
        } catch (SQLException e) {
            closePhysical(c);
        }
    }

    private static void closePhysical(Connection c) {
        try {
            c.close();
        } catch (Exception ignored) {
            // 忽略
        } finally {
            PERMITS.release();
        }
    }

    // ------------------------------------------------------------------ 查询 API

    public static List<Row> rows(String sql, Object... args) {
        List<Row> list = new ArrayList<>();
        try (Connection c = borrow(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, args);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(Row.of(rs));
                }
            }
        } catch (SQLException e) {
            throw new DbException("查询失败：" + e.getMessage() + " | SQL=" + sql, e);
        }
        return list;
    }

    /** 查第一行，没有则返回 null。 */
    public static Row row(String sql, Object... args) {
        List<Row> list = rows(sql, args);
        return list.isEmpty() ? null : list.get(0);
    }

    public static long count(String sql, Object... args) {
        try (Connection c = borrow(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, args);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new DbException("统计失败：" + e.getMessage() + " | SQL=" + sql, e);
        }
    }

    public static int update(String sql, Object... args) {
        try (Connection c = borrow(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, args);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DbException("更新失败：" + e.getMessage() + " | SQL=" + sql, e);
        }
    }

    /** 插入并返回自增主键。 */
    public static long insert(String sql, Object... args) {
        try (Connection c = borrow();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, args);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
            return 0L;
        } catch (SQLException e) {
            throw new DbException("插入失败：" + e.getMessage() + " | SQL=" + sql, e);
        }
    }

    // ---------- 事务内使用：复用同一连接，避免连接池自锁 ----------

    public static int update(Connection c, String sql, Object... args) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, args);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DbException("更新失败：" + e.getMessage() + " | SQL=" + sql, e);
        }
    }

    public static Row row(Connection c, String sql, Object... args) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, args);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Row.of(rs) : null;
            }
        } catch (SQLException e) {
            throw new DbException("查询失败：" + e.getMessage() + " | SQL=" + sql, e);
        }
    }

    public static long count(Connection c, String sql, Object... args) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, args);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new DbException("统计失败：" + e.getMessage() + " | SQL=" + sql, e);
        }
    }

    public static <T> T tx(TxBody<T> body) {
        try (Connection c = borrow()) {
            c.setAutoCommit(false);
            try {
                T value = body.run(c);
                c.commit();
                return value;
            } catch (SQLException | RuntimeException e) {
                try {
                    c.rollback();
                } catch (SQLException ignored) {
                    // 忽略回滚异常
                }
                if (e instanceof RuntimeException re) {
                    throw re;
                }
                throw new DbException("事务执行失败：" + e.getMessage(), e);
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DbException("事务开启失败：" + e.getMessage(), e);
        }
    }

    public static void bind(PreparedStatement ps, Object[] args) throws SQLException {
        if (args == null) {
            return;
        }
        for (int i = 0; i < args.length; i++) {
            Object a = args[i];
            int idx = i + 1;
            if (a == null) {
                ps.setNull(idx, Types.NULL);
            } else if (a instanceof LocalDateTime t) {
                ps.setTimestamp(idx, Timestamp.valueOf(t));
            } else if (a instanceof LocalDate d) {
                ps.setDate(idx, Date.valueOf(d));
            } else {
                ps.setObject(idx, a);
            }
        }
    }

    // ------------------------------------------------------------------ 建表脚本

    /** 执行 classpath 下的 SQL 脚本（语句以分号结尾，-- 开头为注释）。 */
    public static void execScript(String resource) {
        String text = readResource(resource);
        StringBuilder buf = new StringBuilder();
        for (String raw : text.split("\\R")) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("--")) {
                continue;
            }
            int comment = line.indexOf("--");
            if (comment > 0) {
                line = line.substring(0, comment).trim();
            }
            if (line.isEmpty()) {
                continue;
            }
            buf.append(line).append(' ');
            if (line.endsWith(";")) {
                String stmt = buf.toString().trim();
                buf.setLength(0);
                if (stmt.length() > 1) {
                    update(stmt.substring(0, stmt.length() - 1));
                }
            }
        }
        String rest = buf.toString().trim();
        if (!rest.isEmpty()) {
            update(rest);
        }
    }

    /**
     * 读取 classpath 资源。
     *
     * <p>兜底：如果 IDE 打出来的 artifact 里漏了 <code>db/schema-h2.sql</code>
     * （典型情况是用 IDEA 的 war exploded、又没把 sql 目录加进 artifact），
     * 就再从运行目录、工程 sql 目录、系统属性指向的位置找一次，
     * 免得整个应用因为一个 DDL 文件起不来。</p>
     */
    public static String readResource(String resource) {
        try (InputStream in = Db.class.getClassLoader().getResourceAsStream(resource)) {
            if (in != null) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (java.io.IOException e) {
            throw new DbException("读取资源失败：" + resource, e);
        }

        String fileName = resource.substring(resource.lastIndexOf('/') + 1);
        java.util.List<java.io.File> candidates = new java.util.ArrayList<>();
        String dir = System.getProperty("user.dir");
        if (dir != null) {
            candidates.add(new java.io.File(dir, resource.replace('/', java.io.File.separatorChar)));
            // IDEA 里工作目录通常是工程根：直接读 src/main/resources 下的源文件
            candidates.add(new java.io.File(dir, "src/main/resources/"
                    + resource.replace('/', java.io.File.separatorChar)));
            candidates.add(new java.io.File(dir, "sql" + java.io.File.separator + fileName));
            candidates.add(new java.io.File(dir, ".." + java.io.File.separator + "sql"
                    + java.io.File.separator + fileName));
        }
        String custom = System.getProperty("lab.sql.dir");
        if (custom != null && !custom.isBlank()) {
            candidates.add(new java.io.File(custom, fileName));
        }
        for (java.io.File f : candidates) {
            if (f.isFile()) {
                try {
                    return java.nio.file.Files.readString(f.toPath(), StandardCharsets.UTF_8);
                } catch (java.io.IOException ignored) {
                    // 换下一个候选路径
                }
            }
        }
        throw new DbException("找不到资源文件：" + resource
                + "。若是用 IDEA 部署，请确认 artifact（war exploded）里包含 WEB-INF/classes/db/"
                + fileName + "，或直接把 DSH 的 build\\webapp 目录作为部署目录。");
    }

    // ------------------------------------------------------------------ 运维信息

    public static String describe() {
        if (jndiDs != null) {
            return "JNDI DataSource java:comp/env/jdbc/labdb";
        }
        return jdbcUrl;
    }

    /** 当前库是否为内置 H2（决定是否执行内置建表脚本）。 */
    public static boolean isH2() {
        return jndiDs == null && jdbcUrl.contains(":h2:");
    }

    /**
     * 探测数据库是否可写。
     *
     * <p>H2 文件库在上一次进程被强制结束时，可能以只读方式打开，表现为所有写操作抛
     * "The database is read only"。这里用一次建表/删表探测，比读探测更可靠。</p>
     */
    public static boolean writable() {
        try {
            update("CREATE TABLE IF NOT EXISTS __write_probe(id INT)");
            update("DROP TABLE IF EXISTS __write_probe");
            return true;
        } catch (DbException e) {
            return false;
        }
    }

    /**
     * 只读自愈：关闭连接池，把只读的 H2 文件改名备份，再重建一个空库。
     *
     * <p>只对内置 H2 文件库生效；MySQL / JNDI 数据源返回 null，交给 DBA 处理。
     * 备份保留在原目录（<code>xxx.mv.db.bad-时间戳</code>），不会丢数据。</p>
     *
     * @return 备份文件绝对路径；不适用或挪不动时返回 null
     */
    public static synchronized String recoverReadOnly() {
        if (jndiDs != null || !jdbcUrl.startsWith("jdbc:h2:file:")) {
            return null;
        }
        shutdown();

        String path = jdbcUrl.substring("jdbc:h2:file:".length());
        int semi = path.indexOf(';');
        if (semi >= 0) {
            path = path.substring(0, semi);
        }
        java.io.File dbFile = new java.io.File(path + ".mv.db");
        if (!dbFile.exists()) {
            dbFile = new java.io.File(path);
        }
        if (!dbFile.exists()) {
            init();
            return null;
        }

        String stamp = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        java.io.File backup = new java.io.File(dbFile.getAbsolutePath() + ".bad-" + stamp);
        boolean moved = dbFile.renameTo(backup);
        if (!moved) {
            try {
                java.nio.file.Files.copy(dbFile.toPath(), backup.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                java.nio.file.Files.deleteIfExists(dbFile.toPath());
                moved = true;
            } catch (java.io.IOException ignored) {
                // 挪不动就放弃自愈，保持只读，由调用方记录日志
            }
        }
        init();
        return moved ? backup.getAbsolutePath() : null;
    }

    public static int poolSize() {
        return IDLE.size();
    }

    public static int openedConnections() {
        return OPENED.get();
    }

    public static synchronized void shutdown() {
        closed = true;
        Connection c;
        while ((c = IDLE.poll()) != null) {
            try {
                c.close();
            } catch (Exception ignored) {
                // 忽略
            }
        }
    }
}

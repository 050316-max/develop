package com.campus.lab.common;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;

/**
 * 轻量行对象：数据库一行 → LinkedHashMap（列名统一小写）。
 *
 * <p>选择 Map 作为行类型的原因：JSP 的 EL 对 Map 支持最好，
 * <code>${row.name}</code> 可直接取值，不必为每张表写一遍实体类 + 映射代码；
 * 同时 Map 也能被 {@link Json} 直接序列化。</p>
 */
public class Row extends LinkedHashMap<String, Object> {

    private static final long serialVersionUID = 1L;

    /** 从结果集读取当前行，列名转小写，时间统一转 LocalDateTime。 */
    public static Row of(ResultSet rs) throws SQLException {
        Row r = new Row();
        ResultSetMetaData md = rs.getMetaData();
        for (int i = 1; i <= md.getColumnCount(); i++) {
            String label = md.getColumnLabel(i);
            if (label == null || label.isEmpty()) {
                label = md.getColumnName(i);
            }
            r.put(label.toLowerCase(), normalize(rs.getObject(i)));
        }
        return r;
    }

    private static Object normalize(Object v) {
        if (v instanceof Timestamp ts) {
            return ts.toLocalDateTime();
        }
        if (v instanceof java.sql.Date d) {
            return d.toLocalDate();
        }
        if (v instanceof java.sql.Time t) {
            return t.toLocalTime();
        }
        if (v instanceof java.sql.Clob clob) {
            try {
                long len = clob.length();
                return clob.getSubString(1, (int) len);
            } catch (SQLException e) {
                return null;
            }
        }
        return v;
    }

    // ---------- 类型安全读取 ----------

    public String str(String key) {
        Object v = get(key);
        return v == null ? "" : String.valueOf(v);
    }

    public String str(String key, String def) {
        Object v = get(key);
        return v == null || String.valueOf(v).isEmpty() ? def : String.valueOf(v);
    }

    public long lng(String key) {
        return lng(key, 0L);
    }

    public long lng(String key, long def) {
        Object v = get(key);
        if (v == null) {
            return def;
        }
        if (v instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(v).trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public int num(String key) {
        return (int) lng(key, 0L);
    }

    public int num(String key, int def) {
        return (int) lng(key, def);
    }

    public java.math.BigDecimal dec(String key) {
        Object v = get(key);
        if (v == null) {
            return java.math.BigDecimal.ZERO;
        }
        if (v instanceof java.math.BigDecimal bd) {
            return bd;
        }
        if (v instanceof Number n) {
            return java.math.BigDecimal.valueOf(n.doubleValue());
        }
        try {
            return new java.math.BigDecimal(String.valueOf(v).trim());
        } catch (NumberFormatException e) {
            return java.math.BigDecimal.ZERO;
        }
    }

    public double dbl(String key) {        Object v = get(key);
        if (v == null) {
            return 0d;
        }
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(v).trim());
        } catch (NumberFormatException e) {
            return 0d;
        }
    }

    public boolean bool(String key) {
        Object v = get(key);
        if (v == null) {
            return false;
        }
        if (v instanceof Boolean b) {
            return b;
        }
        if (v instanceof Number n) {
            return n.intValue() != 0;
        }
        String s = String.valueOf(v).trim();
        return "1".equals(s) || "true".equalsIgnoreCase(s) || "Y".equalsIgnoreCase(s);
    }

    public LocalDateTime time(String key) {
        Object v = get(key);
        if (v instanceof LocalDateTime t) {
            return t;
        }
        if (v instanceof Timestamp ts) {
            return ts.toLocalDateTime();
        }
        if (v instanceof LocalDate d) {
            return d.atStartOfDay();
        }
        if (v instanceof String s && !s.isBlank()) {
            return Dates.parse(s);
        }
        return null;
    }

    /** 链式构造，便于测试与模拟数据。 */
    public Row with(String key, Object value) {
        put(key, value);
        return this;
    }
}

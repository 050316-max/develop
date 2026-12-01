package com.campus.lab.dao;

import com.campus.lab.common.Page;
import com.campus.lab.common.Row;
import com.campus.lab.config.Db;

import java.util.List;

/** 用户表访问。 */
public final class UserDao {

    private static final String COLS = "id, username, password, real_name, student_no, phone, email, role, status, created_at";

    private UserDao() {
    }

    public static Row findByUsername(String username) {
        return Db.row("SELECT " + COLS + " FROM users WHERE username = ?", username);
    }

    public static Row findById(long id) {
        return Db.row("SELECT " + COLS + " FROM users WHERE id = ?", id);
    }

    public static Page<Row> page(String kw, String role, int pageNo, int pageSize) {
        Sql.W w = new Sql.W();
        w.like("username,real_name,student_no", kw);
        w.eq("role", role);
        long total = Db.count("SELECT COUNT(*) FROM users" + w.where(), w.params());
        List<Row> rows = Db.rows("SELECT " + COLS + " FROM users" + w.where()
                + " ORDER BY id DESC LIMIT ? OFFSET ?", w.paramsPlus(pageSize, (pageNo - 1) * pageSize));
        return new Page<>(rows, total, pageNo, pageSize);
    }

    public static long insert(String username, String passwordHash, String realName,
                              String studentNo, String phone, String email, String role) {
        return Db.insert("INSERT INTO users(username, password, real_name, student_no, phone, email, role, status) "
                        + "VALUES(?,?,?,?,?,?,?,1)",
                username, passwordHash, realName, studentNo, phone, email, role);
    }

    public static int update(long id, String realName, String studentNo, String phone,
                             String email, String role, int status) {
        return Db.update("UPDATE users SET real_name=?, student_no=?, phone=?, email=?, role=?, status=? WHERE id=?",
                realName, studentNo, phone, email, role, status, id);
    }

    public static int updateProfile(long id, String realName, String phone, String email) {
        return Db.update("UPDATE users SET real_name=?, phone=?, email=? WHERE id=?", realName, phone, email, id);
    }

    public static int updatePassword(long id, String passwordHash) {
        return Db.update("UPDATE users SET password=? WHERE id=?", passwordHash, id);
    }

    public static long countAll() {
        return Db.count("SELECT COUNT(*) FROM users");
    }

    public static long countByRole(String role) {
        return Db.count("SELECT COUNT(*) FROM users WHERE role=?", role);
    }

    /** 待审批时需要通知的审批人（管理员 + 教师）。 */
    public static List<Row> staff() {
        return Db.rows("SELECT id, real_name, username FROM users WHERE role IN ('ADMIN','TEACHER') AND status=1");
    }
}

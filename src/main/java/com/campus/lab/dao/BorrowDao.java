package com.campus.lab.dao;

import com.campus.lab.common.Page;
import com.campus.lab.common.Row;
import com.campus.lab.config.Db;

import java.time.LocalDateTime;
import java.util.List;

/** 借用单访问。所有列表查询都带设备名与借用人信息，页面直接渲染。 */
public final class BorrowDao {

    private static final String BASE = "SELECT b.*, e.name AS equipment_name, e.code AS equipment_code, "
            + "e.unit AS unit, u.real_name AS user_name, u.username AS username, u.student_no AS student_no, "
            + "a.real_name AS approver_name "
            + "FROM borrows b "
            + "JOIN equipment e ON e.id = b.equipment_id "
            + "JOIN users u ON u.id = b.user_id "
            + "LEFT JOIN users a ON a.id = b.approve_by ";

    private BorrowDao() {
    }

    public static Page<Row> page(Long userId, String status, String kw, int pageNo, int pageSize) {
        Sql.W w = new Sql.W();
        if (userId != null && userId > 0) {
            w.eq("b.user_id", userId);
        }
        w.eq("b.status", status);
        w.like("e.name,e.code,u.real_name,u.username", kw);
        long total = Db.count("SELECT COUNT(*) FROM borrows b JOIN equipment e ON e.id=b.equipment_id "
                + "JOIN users u ON u.id=b.user_id" + w.where(), w.params());
        List<Row> rows = Db.rows(BASE + w.where() + " ORDER BY b.id DESC LIMIT ? OFFSET ?",
                w.paramsPlus(pageSize, (pageNo - 1) * pageSize));
        return new Page<>(rows, total, pageNo, pageSize);
    }

    public static Row findById(long id) {
        return Db.row(BASE + " WHERE b.id = ?", id);
    }

    public static long insert(String borrowNo, long userId, long equipmentId, int quantity, String purpose,
                              LocalDateTime applyTime, LocalDateTime startTime, LocalDateTime dueTime) {
        return Db.insert("INSERT INTO borrows(borrow_no,user_id,equipment_id,quantity,purpose,apply_time,"
                        + "start_time,due_time,status) VALUES(?,?,?,?,?,?,?,?,'PENDING')",
                borrowNo, userId, equipmentId, quantity, purpose, applyTime, startTime, dueTime);
    }

    public static int approve(long id, long approverId, LocalDateTime now) {
        return Db.update("UPDATE borrows SET status='APPROVED', approve_time=?, approve_by=? "
                + "WHERE id=? AND status='PENDING'", now, approverId, id);
    }

    public static int reject(long id, long approverId, String reason, LocalDateTime now) {
        return Db.update("UPDATE borrows SET status='REJECTED', approve_time=?, approve_by=?, reject_reason=? "
                + "WHERE id=? AND status='PENDING'", now, approverId, reason, id);
    }

    public static int issue(long id, LocalDateTime now) {
        return Db.update("UPDATE borrows SET status='BORROWED', start_time = COALESCE(start_time, ?) "
                + "WHERE id=? AND status='APPROVED'", now, id);
    }

    public static int finish(long id, LocalDateTime returnTime, int overdueDays, java.math.BigDecimal fine) {
        return Db.update("UPDATE borrows SET status='RETURNED', return_time=?, overdue_days=?, fine=? "
                + "WHERE id=? AND status IN ('BORROWED','OVERDUE')", returnTime, overdueDays, fine, id);
    }

    public static int cancel(long id, long userId) {
        return Db.update("UPDATE borrows SET status='CANCELLED' WHERE id=? AND user_id=? AND status='PENDING'",
                id, userId);
    }

    public static int markOverdue(long id, int days) {
        return Db.update("UPDATE borrows SET status='OVERDUE', overdue_days=? WHERE id=? AND status='BORROWED'",
                days, id);
    }

    /** 扫表：借用中且已过应还时间。 */
    public static List<Row> overdueCandidates(LocalDateTime now) {
        return Db.rows(BASE + " WHERE b.status='BORROWED' AND b.due_time < ?", now);
    }

    /** 扫表：即将到期（未来 N 小时内）。 */
    public static List<Row> dueSoonCandidates(LocalDateTime from, LocalDateTime to) {
        return Db.rows(BASE + " WHERE b.status='BORROWED' AND b.due_time >= ? AND b.due_time <= ?", from, to);
    }

    public static long activeCount(long userId) {
        return Db.count("SELECT COUNT(*) FROM borrows WHERE user_id=? AND status IN "
                + "('PENDING','APPROVED','BORROWED','OVERDUE')", userId);
    }

    /** 某台设备进行中的借用笔数（删除设备前的校验）。 */
    public static long countActiveByEquipment(long equipmentId) {
        return Db.count("SELECT COUNT(*) FROM borrows WHERE equipment_id=? AND status IN "
                + "('PENDING','APPROVED','BORROWED','OVERDUE')", equipmentId);
    }

    public static long countByStatus(String status) {
        return Db.count("SELECT COUNT(*) FROM borrows WHERE status=?", status);
    }

    /** 某个用户按状态分组的数量（我的借用页顶部筛选）。 */
    public static java.util.Map<String, Long> countByStatusForUser(long userId) {
        java.util.Map<String, Long> map = new java.util.LinkedHashMap<>();
        for (Row r : Db.rows("SELECT status, COUNT(*) AS c FROM borrows WHERE user_id=? GROUP BY status", userId)) {
            map.put(r.str("status"), r.lng("c"));
        }
        return map;
    }

    /** 全部按状态分组的数量（管理端审批页）。 */
    public static java.util.Map<String, Long> countByStatusAll() {
        java.util.Map<String, Long> map = new java.util.LinkedHashMap<>();
        for (Row r : Db.rows("SELECT status, COUNT(*) AS c FROM borrows GROUP BY status")) {
            map.put(r.str("status"), r.lng("c"));
        }
        return map;
    }

    /** 我的进行中借用（工作台卡片）。 */
    public static List<Row> activeByUser(long userId, int limit) {
        return Db.rows(BASE + " WHERE b.user_id=? AND b.status IN ('PENDING','APPROVED','BORROWED','OVERDUE') "
                + "ORDER BY b.due_time LIMIT ?", userId, limit);
    }

    /** 逾期最多 N 条（管理端工作台）。 */
    public static List<Row> overdueTop(int limit) {
        return Db.rows(BASE + " WHERE b.status IN ('BORROWED','OVERDUE') AND b.due_time < ? "
                + "ORDER BY b.due_time LIMIT ?", com.campus.lab.common.Dates.now(), limit);
    }

    /** 某分类下可借设备（详情页推荐）。 */
    public static List<Row> sameCategory(long equipmentId, long categoryId, int limit) {
        return Db.rows("SELECT e.*, c.name AS category_name FROM equipment e "
                + "LEFT JOIN categories c ON c.id=e.category_id "
                + "WHERE e.id<>? AND e.category_id=? ORDER BY e.status, e.name LIMIT ?",
                equipmentId, categoryId, limit);
    }

    public static long sumQtyByStatus(String status) {
        return Db.count("SELECT COALESCE(SUM(quantity),0) FROM borrows WHERE status=?", status);
    }

    public static long countOverdueNow(LocalDateTime now) {
        return Db.count("SELECT COUNT(*) FROM borrows WHERE status IN ('BORROWED','OVERDUE') AND due_time < ?", now);
    }

    public static java.math.BigDecimal sumFine() {
        return Db.row("SELECT COALESCE(SUM(fine),0) AS s FROM borrows").dec("s");
    }

    /** 热门设备：按借用次数排。 */
    public static List<Row> topEquipment(int limit) {
        return Db.rows("SELECT e.name AS name, COUNT(b.id) AS times, COALESCE(SUM(b.quantity),0) AS qty "
                + "FROM borrows b JOIN equipment e ON e.id=b.equipment_id "
                + "WHERE b.status IN ('BORROWED','OVERDUE','RETURNED') "
                + "GROUP BY e.id, e.name ORDER BY times DESC, qty DESC LIMIT ?", limit);
    }

    /** 近 N 个月的借用趋势（Java 侧按月聚合，避免依赖数据库方言）。 */
    public static List<Row> applyTimesSince(LocalDateTime from) {
        return Db.rows("SELECT apply_time FROM borrows WHERE apply_time >= ?", from);
    }

    public static List<Row> recent(long userId, int limit) {
        return Db.rows(BASE + " WHERE b.user_id=? ORDER BY b.id DESC LIMIT ?", userId, limit);
    }
}

package com.campus.lab.dao;

import com.campus.lab.common.Page;
import com.campus.lab.common.Row;
import com.campus.lab.config.Db;

import java.util.List;

/** 设备与设备分类访问。 */
public final class EquipmentDao {

    private static final String BASE = "SELECT e.*, c.name AS category_name FROM equipment e "
            + "LEFT JOIN categories c ON c.id = e.category_id ";

    private EquipmentDao() {
    }

    public static Page<Row> page(String kw, long categoryId, String status, int pageNo, int pageSize) {
        Sql.W w = new Sql.W();
        w.like("e.name,e.code,e.brand", kw);
        if (categoryId > 0) {
            w.eq("e.category_id", categoryId);
        }
        w.eq("e.status", status);
        long total = Db.count("SELECT COUNT(*) FROM equipment e" + w.where(), w.params());
        List<Row> rows = Db.rows(BASE + w.where() + " ORDER BY e.status, e.code LIMIT ? OFFSET ?",
                w.paramsPlus(pageSize, (pageNo - 1) * pageSize));
        return new Page<>(rows, total, pageNo, pageSize);
    }

    public static Row findById(long id) {
        return Db.row(BASE + " WHERE e.id = ?", id);
    }

    public static Row findByCode(String code) {
        return Db.row(BASE + " WHERE e.code = ?", code);
    }

    /** 借用下拉框用：只列可借的。 */
    public static List<Row> borrowable() {
        return Db.rows(BASE + " WHERE e.status = 'AVAILABLE' AND e.available_qty > 0 ORDER BY e.name");
    }

    public static long insert(String code, String name, long categoryId, String model, String brand,
                              String location, int totalQty, String unit, String status, String description) {
        return Db.insert("INSERT INTO equipment(code,name,category_id,model,brand,location,total_qty,"
                        + "available_qty,unit,status,description) VALUES(?,?,?,?,?,?,?,?,?,?,?)",
                code, name, categoryId, model, brand, location, totalQty, totalQty, unit, status, description);
    }

    public static int update(long id, String name, long categoryId, String model, String brand,
                             String location, int totalQty, String unit, String status, String description) {
        // 总量变化时按"已借出数量"重新计算可借数，避免把在借的库存改没
        return Db.update("UPDATE equipment SET name=?, category_id=?, model=?, brand=?, location=?, "
                        + "available_qty = ? - (total_qty - available_qty), total_qty=?, unit=?, status=?, "
                        + "description=?, updated_at=CURRENT_TIMESTAMP WHERE id=?",
                name, categoryId, model, brand, location, totalQty, totalQty, unit, status, description, id);
    }

    public static int delete(long id) {
        return Db.update("DELETE FROM equipment WHERE id = ?", id);
    }

    /** 扣减可借库存：带 available_qty >= ? 条件，靠数据库保证不超借。 */
    public static int takeStock(long id, int qty) {
        return Db.update("UPDATE equipment SET available_qty = available_qty - ?, "
                + "updated_at=CURRENT_TIMESTAMP WHERE id = ? AND status='AVAILABLE' AND available_qty >= ?", qty, id, qty);
    }

    /** 归还入库。 */
    public static int backStock(long id, int qty) {
        return Db.update("UPDATE equipment SET available_qty = CASE WHEN available_qty + ? > total_qty "
                + "THEN total_qty ELSE available_qty + ? END, updated_at=CURRENT_TIMESTAMP WHERE id = ?", qty, qty, id);
    }

    // ---------- 分类 ----------

    public static List<Row> categories() {
        return Db.rows("SELECT c.*, (SELECT COUNT(*) FROM equipment e WHERE e.category_id=c.id) AS equipment_count "
                + "FROM categories c ORDER BY c.sort_no, c.id");
    }

    public static long insertCategory(String name, String code, int sortNo) {
        return Db.insert("INSERT INTO categories(name, code, sort_no) VALUES(?,?,?)", name, code, sortNo);
    }

    public static int updateCategory(long id, String name, String code, int sortNo) {
        return Db.update("UPDATE categories SET name=?, code=?, sort_no=? WHERE id=?", name, code, sortNo, id);
    }

    public static int deleteCategory(long id) {
        return Db.update("DELETE FROM categories WHERE id=?", id);
    }

    public static long countByCategory(long categoryId) {
        return Db.count("SELECT COUNT(*) FROM equipment WHERE category_id=?", categoryId);
    }

    // ---------- 汇总 ----------

    public static long countAll() {
        return Db.count("SELECT COUNT(*) FROM equipment");
    }

    public static long sumQty() {
        return Db.count("SELECT COALESCE(SUM(total_qty),0) FROM equipment");
    }

    public static long sumAvailable() {
        return Db.count("SELECT COALESCE(SUM(available_qty),0) FROM equipment");
    }

    public static long countBroken() {
        return Db.count("SELECT COUNT(*) FROM equipment WHERE status <> 'AVAILABLE'");
    }

    public static List<Row> categoryDist() {
        return Db.rows("SELECT c.name AS name, COALESCE(SUM(e.total_qty),0) AS qty "
                + "FROM categories c LEFT JOIN equipment e ON e.category_id = c.id "
                + "GROUP BY c.id, c.name ORDER BY qty DESC");
    }
}

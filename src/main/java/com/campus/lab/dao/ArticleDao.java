package com.campus.lab.dao;

import com.campus.lab.common.Page;
import com.campus.lab.common.Row;
import com.campus.lab.config.Db;

import java.util.List;

/** 知识库文章访问。 */
public final class ArticleDao {

    private static final String BASE = "SELECT a.*, u.real_name AS author_name FROM articles a "
            + "LEFT JOIN users u ON u.id = a.author_id ";

    private ArticleDao() {
    }

    public static Page<Row> page(String kw, String category, String status, int pageNo, int pageSize) {
        Sql.W w = new Sql.W();
        w.like("a.title,a.summary,a.tags", kw);
        w.eq("a.category", category);
        w.eq("a.status", status);
        long total = Db.count("SELECT COUNT(*) FROM articles a" + w.where(), w.params());
        List<Row> rows = Db.rows(BASE + w.where() + " ORDER BY a.updated_at DESC LIMIT ? OFFSET ?",
                w.paramsPlus(pageSize, (pageNo - 1) * pageSize));
        return new Page<>(rows, total, pageNo, pageSize);
    }

    public static Row findById(long id) {
        return Db.row(BASE + " WHERE a.id = ?", id);
    }

    /** 建索引用：全部已发布文章。 */
    public static List<Row> publishedAll() {
        return Db.rows("SELECT id, title, category, tags, summary, content FROM articles "
                + "WHERE status = 'PUBLISHED' ORDER BY id");
    }

    public static long insert(String title, String category, String tags, String summary, String content,
                              long authorId, String status) {
        return Db.insert("INSERT INTO articles(title, category, tags, summary, content, author_id, status) "
                + "VALUES(?,?,?,?,?,?,?)", title, category, tags, summary, content, authorId, status);
    }

    public static int update(long id, String title, String category, String tags, String summary, String content,
                             String status) {
        return Db.update("UPDATE articles SET title=?, category=?, tags=?, summary=?, content=?, status=?, "
                + "updated_at=CURRENT_TIMESTAMP WHERE id=?",
                title, category, tags, summary, content, status, id);
    }

    public static int delete(long id) {
        return Db.update("DELETE FROM articles WHERE id = ?", id);
    }

    public static int incViews(long id) {
        return Db.update("UPDATE articles SET views = views + 1 WHERE id = ?", id);
    }

    public static long countByStatus(String status) {
        return Db.count("SELECT COUNT(*) FROM articles WHERE status=?", status);
    }

    public static long sumViews() {
        return Db.count("SELECT COALESCE(SUM(views),0) FROM articles");
    }

    /** 知识库分类（去重）。 */
    public static List<Row> categories() {
        return Db.rows("SELECT category AS name, COUNT(*) AS article_count FROM articles "
                + "WHERE category IS NOT NULL AND category <> '' GROUP BY category ORDER BY article_count DESC");
    }

    public static List<Row> related(long id, String category, int limit) {
        return Db.rows("SELECT id, title, summary, category FROM articles "
                + "WHERE status='PUBLISHED' AND id <> ? AND category = ? ORDER BY views DESC LIMIT ?",
                id, category, limit);
    }

    public static List<Row> hot(int limit) {
        return Db.rows("SELECT id, title, views FROM articles WHERE status='PUBLISHED' "
                + "ORDER BY views DESC, updated_at DESC LIMIT ?", limit);
    }
}

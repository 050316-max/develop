package com.campus.lab.dao;

import com.campus.lab.common.Row;
import com.campus.lab.config.Db;

import java.util.List;

/** 问答日志访问：既做审计，也用来统计热门问题。 */
public final class QaDao {

    private QaDao() {
    }

    public static long log(long userId, String question, String answer, long articleId, double score, String source) {
        return Db.insert("INSERT INTO qa_logs(user_id, question, answer, article_id, score, source) "
                + "VALUES(?,?,?,?,?,?)", userId, question, answer, articleId == 0 ? null : articleId, score, source);
    }

    public static List<Row> recent(long userId, int limit) {
        return Db.rows("SELECT id, question, answer, article_id, score, source, created_at FROM qa_logs "
                + "WHERE user_id=? ORDER BY id DESC LIMIT ?", userId, limit);
    }

    public static List<Row> recentAll(int limit) {
        return Db.rows("SELECT q.*, u.real_name AS user_name FROM qa_logs q "
                + "LEFT JOIN users u ON u.id=q.user_id ORDER BY q.id DESC LIMIT ?", limit);
    }

    public static List<Row> hot(int limit) {
        return Db.rows("SELECT question, COUNT(*) AS times FROM qa_logs "
                + "GROUP BY question ORDER BY times DESC, MAX(created_at) DESC LIMIT ?", limit);
    }

    public static long countAll() {
        return Db.count("SELECT COUNT(*) FROM qa_logs");
    }

    public static long countSince(java.time.LocalDateTime from) {
        return Db.count("SELECT COUNT(*) FROM qa_logs WHERE created_at >= ?", from);
    }

    public static long countMatched() {
        return Db.count("SELECT COUNT(*) FROM qa_logs WHERE article_id IS NOT NULL");
    }
}

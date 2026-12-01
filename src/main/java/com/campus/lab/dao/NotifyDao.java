package com.campus.lab.dao;

import com.campus.lab.common.Page;
import com.campus.lab.common.Row;
import com.campus.lab.config.Db;

import java.time.LocalDateTime;
import java.util.List;

/** 站内通知访问。 */
public final class NotifyDao {

    private NotifyDao() {
    }

    public static long insert(long userId, String type, String title, String content, String link) {
        return Db.insert("INSERT INTO notifications(user_id, type, title, content, link) VALUES(?,?,?,?,?)",
                userId, type, title, content, link);
    }

    public static Page<Row> page(long userId, int pageNo, int pageSize) {
        long total = Db.count("SELECT COUNT(*) FROM notifications WHERE user_id=?", userId);
        List<Row> rows = Db.rows("SELECT * FROM notifications WHERE user_id=? ORDER BY id DESC LIMIT ? OFFSET ?",
                userId, pageSize, (pageNo - 1) * pageSize);
        return new Page<>(rows, total, pageNo, pageSize);
    }

    public static long unread(long userId) {
        return Db.count("SELECT COUNT(*) FROM notifications WHERE user_id=? AND read_flag=0", userId);
    }

    public static int markRead(long id, long userId) {
        return Db.update("UPDATE notifications SET read_flag=1 WHERE id=? AND user_id=?", id, userId);
    }

    public static int markAllRead(long userId) {
        return Db.update("UPDATE notifications SET read_flag=1 WHERE user_id=? AND read_flag=0", userId);
    }

    /** 去重：同类通知在窗口期内只发一次，避免定时任务刷屏。 */
    public static boolean existsRecent(long userId, String type, String link, LocalDateTime since) {
        return Db.count("SELECT COUNT(*) FROM notifications WHERE user_id=? AND type=? AND link=? AND created_at>=?",
                userId, type, link, since) > 0;
    }

    public static long countAll() {
        return Db.count("SELECT COUNT(*) FROM notifications");
    }
}

package com.campus.lab.service;

import com.campus.lab.common.Page;
import com.campus.lab.common.Row;
import com.campus.lab.dao.NotifyDao;
import com.campus.lab.dao.UserDao;

/** 站内通知。 */
public final class NotifyService {

    private NotifyService() {
    }

    public static void send(long userId, String type, String title, String content, String link) {
        if (userId <= 0) {
            return;
        }
        NotifyDao.insert(userId, type, title, content, link);
    }

    /** 通知所有审批人（管理员 + 教师）。 */
    public static void sendStaff(String type, String title, String content, String link) {
        for (Row s : UserDao.staff()) {
            send(s.lng("id"), type, title, content, link);
        }
    }

    public static long unread(long userId) {
        return userId <= 0 ? 0 : NotifyDao.unread(userId);
    }

    public static Page<Row> page(long userId, int pageNo, int pageSize) {
        return NotifyDao.page(userId, pageNo, pageSize);
    }

    public static void markRead(long id, long userId) {
        NotifyDao.markRead(id, userId);
    }

    public static void markAllRead(long userId) {
        NotifyDao.markAllRead(userId);
    }
}

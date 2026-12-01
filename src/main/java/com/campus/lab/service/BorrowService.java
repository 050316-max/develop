package com.campus.lab.service;

import com.campus.lab.common.BizException;
import com.campus.lab.common.Dates;
import com.campus.lab.common.Dict;
import com.campus.lab.common.Row;
import com.campus.lab.common.Str;
import com.campus.lab.config.Cfg;
import com.campus.lab.config.Db;
import com.campus.lab.dao.BorrowDao;
import com.campus.lab.dao.EquipmentDao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 借用业务：申请 → 审批 → 领取 → 归还，以及逾期判定。
 *
 * <p>关键的两个一致性点：</p>
 * <ol>
 *   <li>审批扣库存与状态变更在同一事务里，库存扣不动就整体回滚，不会出现「批了但没库存」。</li>
 *   <li>归还时回补库存与结算罚金也在同一事务，并且用状态条件更新避免重复归还。</li>
 * </ol>
 */
public final class BorrowService {

    private BorrowService() {
    }

    // ------------------------------------------------------------------ 申请

    public static long apply(long userId, long equipmentId, int quantity,
                             LocalDateTime start, LocalDateTime due, String purpose) {
        if (quantity <= 0) {
            throw new BizException("借用数量必须大于 0");
        }
        Row eq = EquipmentDao.findById(equipmentId);
        if (eq == null) {
            throw new BizException("设备不存在或已下架");
        }
        if (!"AVAILABLE".equals(eq.str("status"))) {
            throw new BizException("该设备当前不可借（" + Dict.of(Dict.EQUIP, eq.str("status")) + "）");
        }
        if (eq.num("available_qty") < quantity) {
            throw new BizException("库存不足，当前可借 " + eq.num("available_qty") + eq.str("unit", "台"));
        }

        LocalDateTime now = Dates.now();
        LocalDateTime realStart = start == null ? now : start;
        if (due == null) {
            throw new BizException("请选择预计归还时间");
        }
        if (!due.isAfter(realStart)) {
            throw new BizException("归还时间必须晚于开始时间");
        }
        if (realStart.isBefore(now.minusHours(1))) {
            throw new BizException("开始时间不能早于当前时间");
        }
        long days = Dates.daysBetween(realStart, due);
        if (days > Cfg.maxBorrowDays()) {
            throw new BizException("单次借用不能超过 " + Cfg.maxBorrowDays() + " 天");
        }
        if (BorrowDao.activeCount(userId) >= Cfg.maxActiveBorrows()) {
            throw new BizException("你还有 " + Cfg.maxActiveBorrows() + " 笔借用未结束，请先归还再申请");
        }

        String no = nextNo(now);
        long id = BorrowDao.insert(no, userId, equipmentId, quantity, Str.trim(purpose), now, realStart, due);

        NotifyService.sendStaff("BORROW", "新的借用申请",
                "借用单 " + no + "：" + eq.str("name") + " × " + quantity + "，请及时审批。",
                "/admin/borrow?status=PENDING");
        return id;
    }

    private static String nextNo(LocalDateTime now) {
        return "JY" + now.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", (int) (Math.random() * 1000));
    }

    // ------------------------------------------------------------------ 审批

    public static void approve(long borrowId, long approverId) {
        Row b = require(borrowId);
        if (!"PENDING".equals(b.str("status"))) {
            throw new BizException("该申请已处理，当前状态：" + Dict.of(Dict.BORROW, b.str("status")));
        }
        int qty = b.num("quantity");
        LocalDateTime now = Dates.now();

        Db.tx(c -> {
            int n = Db.update(c, "UPDATE equipment SET available_qty = available_qty - ?, "
                            + "updated_at=CURRENT_TIMESTAMP WHERE id=? AND status='AVAILABLE' AND available_qty >= ?",
                    qty, b.lng("equipment_id"), qty);
            if (n == 0) {
                throw new BizException("设备库存不足或已停用，无法通过审批");
            }
            int m = Db.update(c, "UPDATE borrows SET status='APPROVED', approve_time=?, approve_by=? "
                    + "WHERE id=? AND status='PENDING'", now, approverId, borrowId);
            if (m == 0) {
                throw new BizException("申请状态已变化，请刷新后重试");
            }
            return null;
        });

        NotifyService.send(b.lng("user_id"), "APPROVE", "借用申请已通过",
                "《" + b.str("equipment_name") + "》借用申请已通过，请在开始时间后到 " + b.str("location", "实验室") + " 领取。",
                "/borrow/my");
    }

    public static void reject(long borrowId, long approverId, String reason) {
        Row b = require(borrowId);
        if (!"PENDING".equals(b.str("status"))) {
            throw new BizException("该申请已处理，当前状态：" + Dict.of(Dict.BORROW, b.str("status")));
        }
        String r = Str.blank(reason) ? "不符合借用条件" : reason.trim();
        int m = BorrowDao.reject(borrowId, approverId, r, Dates.now());
        if (m == 0) {
            throw new BizException("申请状态已变化，请刷新后重试");
        }
        NotifyService.send(b.lng("user_id"), "APPROVE", "借用申请被驳回",
                "《" + b.str("equipment_name") + "》的申请未通过，原因：" + r, "/borrow/my");
    }

    public static void issue(long borrowId) {
        Row b = require(borrowId);
        if (!"APPROVED".equals(b.str("status"))) {
            throw new BizException("只有「待领取」的借用单可以确认领取");
        }
        int m = BorrowDao.issue(borrowId, Dates.now());
        if (m == 0) {
            throw new BizException("状态已变化，请刷新后重试");
        }
        NotifyService.send(b.lng("user_id"), "BORROW", "设备已领取",
                "《" + b.str("equipment_name") + "》已确认领取，请于 " + Dates.fmt(b.time("due_time")) + " 前归还。",
                "/borrow/my");
    }

    // ------------------------------------------------------------------ 归还

    /** @param staff true 表示管理员/教师代还，否则校验是否本人 */
    public static Row giveBack(long borrowId, long operatorId, boolean staff) {
        Row b = require(borrowId);
        String status = b.str("status");
        if (!"BORROWED".equals(status) && !"OVERDUE".equals(status)) {
            throw new BizException("该借用单当前状态为「" + Dict.of(Dict.BORROW, status) + "」，不能归还");
        }
        if (!staff && b.lng("user_id") != operatorId) {
            throw new BizException("只能归还自己的借用单");
        }

        LocalDateTime now = Dates.now();
        int overdueDays = (int) Dates.daysBetween(b.time("due_time"), now);
        BigDecimal fine = BigDecimal.valueOf(overdueDays)
                .multiply(BigDecimal.valueOf(b.num("quantity")))
                .multiply(BigDecimal.valueOf(Cfg.finePerDay()));
        int qty = b.num("quantity");
        long eqId = b.lng("equipment_id");

        Db.tx(c -> {
            int m = Db.update(c, "UPDATE borrows SET status='RETURNED', return_time=?, overdue_days=?, fine=? "
                    + "WHERE id=? AND status IN ('BORROWED','OVERDUE')", now, overdueDays, fine, borrowId);
            if (m == 0) {
                throw new BizException("该借用单已被处理，请刷新后重试");
            }
            Db.update(c, "UPDATE equipment SET available_qty = CASE WHEN available_qty + ? > total_qty "
                    + "THEN total_qty ELSE available_qty + ? END, updated_at=CURRENT_TIMESTAMP WHERE id=?",
                    qty, qty, eqId);
            return null;
        });

        String msg = overdueDays > 0
                ? "《" + b.str("equipment_name") + "》已归还，逾期 " + overdueDays + " 天，应缴罚金 " + Dates.money(fine) + " 元。"
                : "《" + b.str("equipment_name") + "》已按时归还，感谢配合。";
        NotifyService.send(b.lng("user_id"), "RETURN", "归还完成", msg, "/borrow/my");
        return BorrowDao.findById(borrowId);
    }

    public static void cancel(long borrowId, long userId) {
        Row b = require(borrowId);
        if (b.lng("user_id") != userId) {
            throw new BizException("只能取消自己的申请");
        }
        if (!"PENDING".equals(b.str("status"))) {
            throw new BizException("只有待审批的申请可以取消");
        }
        int m = BorrowDao.cancel(borrowId, userId);
        if (m == 0) {
            throw new BizException("取消失败，请刷新后重试");
        }
    }

    // ------------------------------------------------------------------ 逾期扫描

    /**
     * 把「借用中且已过应还时间」的单据标记为逾期，并给借用人发提醒。
     *
     * @return 本次新标记的数量
     */
    public static int markOverdue() {
        LocalDateTime now = Dates.now();
        List<Row> list = BorrowDao.overdueCandidates(now);
        int count = 0;
        for (Row b : list) {
            int days = (int) Dates.daysBetween(b.time("due_time"), now);
            int m = BorrowDao.markOverdue(b.lng("id"), days);
            if (m == 0) {
                continue;
            }
            count++;
            String link = "/borrow/my";
            if (!com.campus.lab.dao.NotifyDao.existsRecent(b.lng("user_id"), "OVERDUE", link, now.minusHours(12))) {
                NotifyService.send(b.lng("user_id"), "OVERDUE", "设备已逾期",
                        "《" + b.str("equipment_name") + "》应于 " + Dates.fmt(b.time("due_time"))
                                + " 归还，已逾期 " + days + " 天，请尽快归还（罚金 "
                                + Dates.money(BigDecimal.valueOf(days).multiply(BigDecimal.valueOf(b.num("quantity")))
                                .multiply(BigDecimal.valueOf(Cfg.finePerDay()))) + " 元）。",
                        link);
            }
        }
        return count;
    }

    /** 到期前提醒（默认提前 24 小时）。 */
    public static int remindDueSoon() {
        LocalDateTime now = Dates.now();
        LocalDateTime to = now.plusHours(Cfg.dueSoonHours());
        List<Row> list = BorrowDao.dueSoonCandidates(now, to);
        int count = 0;
        for (Row b : list) {
            String link = "/borrow/my";
            if (com.campus.lab.dao.NotifyDao.existsRecent(b.lng("user_id"), "DUE_SOON", link, now.minusHours(24))) {
                continue;
            }
            NotifyService.send(b.lng("user_id"), "DUE_SOON", "设备即将到期",
                    "《" + b.str("equipment_name") + "》将于 " + Dates.fmt(b.time("due_time")) + " 到期，请按时归还。",
                    link);
            count++;
        }
        return count;
    }

    // ------------------------------------------------------------------ 查询

    public static Row require(long borrowId) {
        Row b = BorrowDao.findById(borrowId);
        if (b == null) {
            throw new BizException("借用单不存在");
        }
        return b;
    }

    public static long activeCount(long userId) {
        return BorrowDao.activeCount(userId);
    }
}

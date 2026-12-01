package com.campus.lab.job;

import com.campus.lab.config.Cfg;
import com.campus.lab.service.BorrowService;
import jakarta.servlet.ServletContext;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 逾期巡检任务。
 *
 * <p>每 5 分钟（可配）执行一次：把过期的借用单标记为逾期并推送提醒，
 * 同时给 24 小时内到期的借用单发「即将到期」提醒。用守护线程，容器停止时随之结束。</p>
 */
public final class OverdueJob implements Runnable {

    private final ServletContext ctx;

    public OverdueJob(ServletContext ctx) {
        this.ctx = ctx;
    }

    @Override
    public void run() {
        try {
            int overdue = BorrowService.markOverdue();
            int soon = BorrowService.remindDueSoon();
            if (overdue > 0 || soon > 0) {
                ctx.log("[逾期巡检] 新标记逾期 " + overdue + " 笔，到期提醒 " + soon + " 条");
            }
        } catch (Throwable t) {
            ctx.log("[逾期巡检] 执行失败", t);
        }
    }

    /** 启动定时器。 */
    public static ScheduledExecutorService start(ServletContext ctx) {
        ScheduledExecutorService ses = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "overdue-scanner");
            t.setDaemon(true);
            return t;
        });
        long period = Cfg.scanMinutes();
        ses.scheduleWithFixedDelay(new OverdueJob(ctx), 10, period * 60, TimeUnit.SECONDS);
        ctx.log("[逾期巡检] 已启动，间隔 " + period + " 分钟");
        return ses;
    }
}

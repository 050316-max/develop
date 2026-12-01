package com.campus.lab.web;

import com.campus.lab.common.Dates;
import com.campus.lab.common.DbException;
import com.campus.lab.config.Cfg;
import com.campus.lab.config.Db;
import com.campus.lab.config.SeedData;
import com.campus.lab.job.OverdueJob;
import com.campus.lab.service.KnowledgeService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.time.LocalDateTime;
import java.util.concurrent.ScheduledExecutorService;

/**
 * 应用启动入口：初始化配置与连接池 → 建表 → 灌演示数据 → 建检索索引 → 启动逾期巡检。
 */
@WebListener
public class AppListener implements ServletContextListener {

    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        long t0 = System.currentTimeMillis();

        Cfg.init(ctx);
        Db.init();
        if (Db.isH2()) {
            // 上次进程被强制结束时，H2 可能以只读方式打开；自动备份坏文件并重建，避免整站 500
            if (!Db.writable()) {
                String backup = Db.recoverReadOnly();
                ctx.log("[init] 数据库处于只读状态（上次未正常关闭），已备份为 " + backup + " 并重建空库");
            }
            Db.execScript("db/schema-h2.sql");
        } else {
            ctx.log("[init] 非 H2 数据库，跳过内置建表脚本，请先执行 sql/schema-mysql.sql");
        }
        SeedData.ensure();
        KnowledgeService.invalidate();

        ctx.setAttribute("appName", "校园实验设备借用平台");
        ctx.setAttribute("appVersion", "1.0.0");
        ctx.setAttribute("startedAt", Dates.fmtHms(LocalDateTime.now()));
        ctx.setAttribute("dbInfo", Db.describe());
        ctx.setAttribute("llmEnabled", Cfg.llmEnabled());

        scheduler = OverdueJob.start(ctx);

        ctx.log("[init] 启动完成，用时 " + (System.currentTimeMillis() - t0) + "ms，数据库=" + Db.describe());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
        Db.shutdown();
        sce.getServletContext().log("[init] 已关闭连接池");
    }
}

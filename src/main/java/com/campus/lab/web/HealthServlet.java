package com.campus.lab.web;

import com.campus.lab.common.Api;
import com.campus.lab.common.Dates;
import com.campus.lab.common.Row;
import com.campus.lab.common.Web;
import com.campus.lab.config.Cfg;
import com.campus.lab.config.Db;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 健康检查：部署与联调时用来确认应用、数据库、问答引擎都正常。 */
@WebServlet("/api/health")
public class HealthServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Row info = new Row();
        try {
            long n = Db.count("SELECT 1");
            info.put("db", "up");
            info.put("dbCheck", n);
        } catch (RuntimeException e) {
            info.put("db", "down");
            info.put("dbError", e.getMessage());
        }
        info.put("app", getServletContext().getAttribute("appName"));
        info.put("version", getServletContext().getAttribute("appVersion"));
        info.put("startedAt", getServletContext().getAttribute("startedAt"));
        info.put("dbUrl", Db.describe());
        info.put("poolIdle", Db.poolSize());
        info.put("llm", Cfg.llmEnabled() ? "on" : "off(本地检索式问答)");
        info.put("time", Dates.fmtHms(java.time.LocalDateTime.now()));
        Web.json(resp, Api.ok(info));
    }
}

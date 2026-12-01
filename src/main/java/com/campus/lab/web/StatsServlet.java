package com.campus.lab.web;

import com.campus.lab.common.Api;
import com.campus.lab.common.Web;
import com.campus.lab.config.Cfg;
import com.campus.lab.config.Db;
import com.campus.lab.service.QaService;
import com.campus.lab.service.StatsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** 统计看板：页面 + 概览接口。 */
@WebServlet({"/admin/stats", "/api/stats/*"})
public class StatsServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (req.getServletPath().startsWith("/api/")) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("overview", StatsService.overview());
            m.put("trend", StatsService.trend(6));
            m.put("categories", StatsService.categoryDist());
            m.put("top", StatsService.topEquipment(5));
            Web.json(resp, Api.ok(m));
            return;
        }
        req.setAttribute("ov", StatsService.overview());
        req.setAttribute("trend", StatsService.trend(6));
        req.setAttribute("categoryDist", StatsService.categoryDist());
        req.setAttribute("topEquipment", StatsService.topEquipment(6));
        req.setAttribute("statusDist", StatsService.borrowStatusDist());
        req.setAttribute("quality", QaService.quality());
        req.setAttribute("dbInfo", Db.describe());
        req.setAttribute("llmEnabled", Cfg.llmEnabled());
        req.setAttribute("dbPool", Db.poolSize());
        req.setAttribute("dbOpened", Db.openedConnections());
        render(req, resp, "admin/stats", "adminStats");
    }
}

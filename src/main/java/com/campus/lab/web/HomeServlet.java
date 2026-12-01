package com.campus.lab.web;

import com.campus.lab.common.Dates;
import com.campus.lab.common.Row;
import com.campus.lab.common.Web;
import com.campus.lab.dao.BorrowDao;
import com.campus.lab.service.KnowledgeService;
import com.campus.lab.service.NotifyService;
import com.campus.lab.service.QaService;
import com.campus.lab.service.StatsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 工作台首页：按角色展示不同的概览内容。 */
@WebServlet("/home")
public class HomeServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Row me = Web.me(req);
        long uid = me.lng("id");

        req.setAttribute("ov", StatsService.overview());
        req.setAttribute("myBorrows", BorrowDao.activeByUser(uid, 5));
        req.setAttribute("notices", NotifyService.page(uid, 1, 5).getRows());
        req.setAttribute("hotArticles", KnowledgeService.hot(5));
        req.setAttribute("suggestions", QaService.suggestions());
        req.setAttribute("trend", StatsService.trend(6));

        if (Web.isStaff(req)) {
            req.setAttribute("pendingList", BorrowDao.page(null, "PENDING", "", 1, 5).getRows());
            req.setAttribute("overdueList", BorrowDao.overdueTop(5));
            req.setAttribute("topEquipment", StatsService.topEquipment(5));
        }
        req.setAttribute("today", Dates.fmtDate(Dates.now()));
        render(req, resp, "home", "home");
    }
}

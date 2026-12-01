package com.campus.lab.web;

import com.campus.lab.common.BizException;
import com.campus.lab.common.Dates;
import com.campus.lab.common.Row;
import com.campus.lab.common.Web;
import com.campus.lab.dao.BorrowDao;
import com.campus.lab.service.BorrowService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 管理端审批中心：审批、驳回、确认领取、代归还。 */
@WebServlet("/admin/borrow/*")
public class AdminBorrowServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String status = Web.p(req, "status");
        String kw = Web.p(req, "kw");
        int pageNo = Web.pageNo(req);

        req.setAttribute("page", BorrowDao.page(null, status, kw, pageNo, DEFAULT_PAGE_SIZE));
        req.setAttribute("statusCounts", BorrowDao.countByStatusAll());
        req.setAttribute("status", status);
        req.setAttribute("kw", kw);
        req.setAttribute("overdueCount", BorrowDao.countOverdueNow(Dates.now()));
        render(req, resp, "admin/borrow", "adminBorrow");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long id = id(req);
        String back = req.getContextPath() + "/admin/borrow?status=" + Web.p(req, "backStatus");
        switch (sub(req)) {
            case "/approve" -> act(req, resp, "审批通过，库存已扣减", back,
                    () -> BorrowService.approve(id, Web.meId(req)));
            case "/reject" -> {
                String reason = Web.p(req, "reason");
                act(req, resp, "已驳回该申请", back,
                        () -> BorrowService.reject(id, Web.meId(req), reason));
            }
            case "/issue" -> act(req, resp, "已确认领取", back,
                    () -> BorrowService.issue(id));
            case "/return" -> giveBack(req, resp, id, back);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void giveBack(HttpServletRequest req, HttpServletResponse resp, long id, String back)
            throws IOException {
        try {
            Row b = BorrowService.giveBack(id, Web.meId(req), true);
            int days = b.num("overdue_days");
            Web.flashOk(req, days > 0
                    ? "已归还，逾期 " + days + " 天，罚金 " + Dates.money(b.get("fine")) + " 元"
                    : "已归还入库");
            resp.sendRedirect(back);
        } catch (BizException e) {
            Web.flashErr(req, e.getMessage());
            resp.sendRedirect(back);
        }
    }
}

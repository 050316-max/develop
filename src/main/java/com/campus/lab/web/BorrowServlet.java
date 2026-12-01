package com.campus.lab.web;

import com.campus.lab.common.BizException;
import com.campus.lab.common.Row;
import com.campus.lab.common.Web;
import com.campus.lab.dao.BorrowDao;
import com.campus.lab.service.BorrowService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 学生端：我的借用、取消申请、归还设备。 */
@WebServlet("/borrow/*")
public class BorrowServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/detail".equals(sub(req))) {
            detail(req, resp);
            return;
        }
        my(req, resp);
    }

    private void my(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long uid = Web.meId(req);
        String status = Web.p(req, "status");
        int pageNo = Web.pageNo(req);

        req.setAttribute("page", BorrowDao.page(uid, status, Web.p(req, "kw"), pageNo, DEFAULT_PAGE_SIZE));
        req.setAttribute("statusCounts", BorrowDao.countByStatusForUser(uid));
        req.setAttribute("status", status);
        req.setAttribute("kw", Web.p(req, "kw"));
        req.setAttribute("activeCount", BorrowService.activeCount(uid));
        render(req, resp, "borrow/my", "borrow");
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Row b = BorrowDao.findById(id(req));
        if (b == null || (b.lng("user_id") != Web.meId(req) && !Web.isStaff(req))) {
            notFound(req, resp, "借用单");
            return;
        }
        req.setAttribute("b", b);
        render(req, resp, "borrow/detail", "borrow");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = sub(req);
        String back = req.getContextPath() + "/borrow/my";
        switch (path) {
            case "/cancel" -> act(req, resp, "申请已取消", back,
                    () -> BorrowService.cancel(id(req), Web.meId(req)));
            case "/return" -> giveBack(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void giveBack(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String back = req.getContextPath() + "/borrow/my";
        try {
            Row b = BorrowService.giveBack(id(req), Web.meId(req), Web.isStaff(req));
            int days = b.num("overdue_days");
            String msg = days > 0
                    ? "归还成功，逾期 " + days + " 天，应缴罚金 " + com.campus.lab.common.Dates.money(b.get("fine")) + " 元"
                    : "归还成功，感谢配合";
            Web.flashOk(req, msg);
            resp.sendRedirect(back);
        } catch (BizException e) {
            Web.flashErr(req, e.getMessage());
            resp.sendRedirect(back);
        } catch (RuntimeException e) {
            getServletContext().log("归还失败", e);
            Web.flashErr(req, "归还失败，请稍后重试");
            resp.sendRedirect(back);
        }
    }
}

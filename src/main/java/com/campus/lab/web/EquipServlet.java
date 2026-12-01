package com.campus.lab.web;

import com.campus.lab.common.Dates;
import com.campus.lab.common.Row;
import com.campus.lab.common.Web;
import com.campus.lab.dao.BorrowDao;
import com.campus.lab.dao.EquipmentDao;
import com.campus.lab.service.BorrowService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;

/** 设备浏览与借用申请。 */
@WebServlet("/equip/*")
public class EquipServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/detail".equals(sub(req))) {
            detail(req, resp);
        } else {
            list(req, resp);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String kw = Web.p(req, "kw");
        long categoryId = Web.l(req, "category", 0);
        int pageNo = Web.pageNo(req);

        req.setAttribute("page", EquipmentDao.page(kw, categoryId, null, pageNo, 9));
        req.setAttribute("categories", EquipmentDao.categories());
        req.setAttribute("kw", kw);
        req.setAttribute("categoryId", categoryId);
        req.setAttribute("myActive", BorrowService.activeCount(Web.meId(req)));
        render(req, resp, "equip/list", "equip");
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long id = id(req);
        Row device = EquipmentDao.findById(id);
        if (device == null) {
            notFound(req, resp, "设备");
            return;
        }
        req.setAttribute("device", device);
        req.setAttribute("related", BorrowDao.sameCategory(id, device.lng("category_id"), 4));
        req.setAttribute("myActive", BorrowService.activeCount(Web.meId(req)));
        req.setAttribute("today", Dates.fmtDate(Dates.now()));
        render(req, resp, "equip/detail", "equip");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!"/apply".equals(sub(req))) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        long equipmentId = Web.l(req, "equipmentId", 0);
        int quantity = Web.i(req, "quantity", 1);
        String purpose = Web.p(req, "purpose");
        LocalDateTime start = Dates.parse(Web.p(req, "startTime"));
        LocalDateTime due = Dates.parse(Web.p(req, "dueTime"));

        act(req, resp, "借用申请已提交，等待审批",
                req.getContextPath() + "/borrow/my",
                req.getContextPath() + "/equip/detail?id=" + equipmentId,
                () -> BorrowService.apply(Web.meId(req), equipmentId, quantity, start, due, purpose));
    }
}

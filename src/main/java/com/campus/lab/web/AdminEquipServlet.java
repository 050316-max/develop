package com.campus.lab.web;

import com.campus.lab.common.Row;
import com.campus.lab.common.Web;
import com.campus.lab.dao.EquipmentDao;
import com.campus.lab.service.EquipmentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 管理端：设备与分类维护。 */
@WebServlet("/admin/equip/*")
public class AdminEquipServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = sub(req);
        switch (path) {
            case "/edit" -> form(req, resp);
            case "/category" -> category(req, resp);
            default -> list(req, resp);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String kw = Web.p(req, "kw");
        long categoryId = Web.l(req, "category", 0);
        String status = Web.p(req, "status");
        req.setAttribute("page", EquipmentDao.page(kw, categoryId, status, Web.pageNo(req), DEFAULT_PAGE_SIZE));
        req.setAttribute("categories", EquipmentDao.categories());
        req.setAttribute("kw", kw);
        req.setAttribute("categoryId", categoryId);
        req.setAttribute("status", status);
        render(req, resp, "admin/equip", "adminEquip");
    }

    private void form(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long id = id(req);
        if (id > 0) {
            Row device = EquipmentDao.findById(id);
            if (device == null) {
                notFound(req, resp, "设备");
                return;
            }
            req.setAttribute("device", device);
        }
        req.setAttribute("categories", EquipmentDao.categories());
        render(req, resp, "admin/equip-form", "adminEquip");
    }

    private void category(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("categories", EquipmentDao.categories());
        render(req, resp, "admin/category", "adminEquip");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = sub(req);
        String list = req.getContextPath() + "/admin/equip";
        switch (path) {
            case "/save" -> {
                Long id = id(req) > 0 ? id(req) : null;
                String code = Web.p(req, "code");
                String name = Web.p(req, "name");
                long categoryId = Web.l(req, "categoryId", 0);
                String model = Web.p(req, "model");
                String brand = Web.p(req, "brand");
                String location = Web.p(req, "location");
                int totalQty = Web.i(req, "totalQty", 1);
                String unit = Web.p(req, "unit", "台");
                String status = Web.p(req, "status", "AVAILABLE");
                String description = Web.p(req, "description");
                act(req, resp, id == null ? "设备已新增" : "设备已更新", list,
                        () -> EquipmentService.save(id, code, name, categoryId, model, brand,
                                location, totalQty, unit, status, description));
            }
            case "/delete" -> act(req, resp, "设备已删除", list,
                    () -> EquipmentService.delete(id(req)));
            case "/category/save" -> {
                Long cid = id(req) > 0 ? id(req) : null;
                act(req, resp, "分类已保存", req.getContextPath() + "/admin/equip/category",
                        () -> EquipmentService.saveCategory(cid, Web.p(req, "name"),
                                Web.p(req, "code"), Web.i(req, "sortNo", 0)));
            }
            case "/category/delete" -> act(req, resp, "分类已删除",
                    req.getContextPath() + "/admin/equip/category",
                    () -> EquipmentService.deleteCategory(id(req)));
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}

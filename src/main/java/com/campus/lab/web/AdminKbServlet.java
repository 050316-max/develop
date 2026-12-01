package com.campus.lab.web;

import com.campus.lab.common.Row;
import com.campus.lab.common.Web;
import com.campus.lab.dao.ArticleDao;
import com.campus.lab.service.KnowledgeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 管理端：知识库文章维护。 */
@WebServlet("/admin/kb/*")
public class AdminKbServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/edit".equals(sub(req))) {
            form(req, resp);
            return;
        }
        String kw = Web.p(req, "kw");
        String category = Web.p(req, "category");
        String status = Web.p(req, "status");
        req.setAttribute("page", ArticleDao.page(kw, category, status, Web.pageNo(req), DEFAULT_PAGE_SIZE));
        req.setAttribute("categories", ArticleDao.categories());
        req.setAttribute("kw", kw);
        req.setAttribute("category", category);
        req.setAttribute("status", status);
        render(req, resp, "admin/kb", "adminKb");
    }

    private void form(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long id = id(req);
        if (id > 0) {
            Row a = ArticleDao.findById(id);
            if (a == null) {
                notFound(req, resp, "文章");
                return;
            }
            req.setAttribute("a", a);
        }
        req.setAttribute("categories", ArticleDao.categories());
        render(req, resp, "admin/kb-form", "adminKb");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String back = req.getContextPath() + "/admin/kb";
        switch (sub(req)) {
            case "/save" -> {
                Long id = id(req) > 0 ? id(req) : null;
                act(req, resp, id == null ? "文章已创建" : "文章已保存", back, () -> {
                    long newId = KnowledgeService.save(id, Web.p(req, "title"), Web.p(req, "category"),
                            Web.p(req, "tags"), Web.p(req, "summary"), Web.p(req, "content"),
                            Web.p(req, "status", "PUBLISHED"), Web.meId(req));
                    if (newId <= 0) {
                        throw new com.campus.lab.common.BizException("保存失败");
                    }
                });
            }
            case "/delete" -> act(req, resp, "文章已删除", back,
                    () -> KnowledgeService.delete(id(req)));
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}

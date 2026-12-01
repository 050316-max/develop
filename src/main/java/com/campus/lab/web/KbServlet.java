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

/** 知识库浏览（所有人可见，仅展示已发布文章）。 */
@WebServlet("/kb/*")
public class KbServlet extends BaseServlet {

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
        String category = Web.p(req, "category");
        req.setAttribute("page", ArticleDao.page(kw, category, "PUBLISHED", Web.pageNo(req), 8));
        req.setAttribute("categories", ArticleDao.categories());
        req.setAttribute("hot", ArticleDao.hot(5));
        req.setAttribute("kw", kw);
        req.setAttribute("category", category);
        render(req, resp, "kb/list", "kb");
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Row article = KnowledgeService.detail(id(req));
        if (article == null || !"PUBLISHED".equals(article.str("status"))) {
            notFound(req, resp, "文章");
            return;
        }
        req.setAttribute("a", article);
        req.setAttribute("related", KnowledgeService.related(article, 4));
        req.setAttribute("hot", ArticleDao.hot(5));
        render(req, resp, "kb/detail", "kb");
    }
}

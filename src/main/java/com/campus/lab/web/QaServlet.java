package com.campus.lab.web;

import com.campus.lab.common.Api;
import com.campus.lab.common.BizException;
import com.campus.lab.common.Web;
import com.campus.lab.service.QaService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/** 智能问答：页面 + JSON 接口。 */
@WebServlet({"/qa", "/api/qa/*"})
public class QaServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (req.getServletPath().startsWith("/api/")) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        long uid = Web.meId(req);
        req.setAttribute("suggestions", QaService.suggestions());
        req.setAttribute("hot", QaService.hot(8));
        req.setAttribute("recent", QaService.recent(uid, 6));
        req.setAttribute("quality", QaService.quality());
        req.setAttribute("prefill", Web.p(req, "q"));
        render(req, resp, "qa", "qa");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!"/api/qa/ask".equals(req.getServletPath() + req.getPathInfo())) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String question = Web.p(req, "question");
        try {
            Map<String, Object> result = QaService.ask(Web.meId(req), question);
            Web.json(resp, Api.ok(result));
        } catch (BizException e) {
            Web.json(resp, Api.fail(400, e.getMessage()));
        } catch (RuntimeException e) {
            getServletContext().log("问答失败", e);
            Web.json(resp, Api.fail(500, "问答服务暂时不可用，请稍后重试"));
        }
    }
}

package com.campus.lab.web;

import com.campus.lab.common.Api;
import com.campus.lab.common.Row;
import com.campus.lab.common.Web;
import com.campus.lab.service.NotifyService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** 站内通知列表、已读标记与未读数接口。 */
@WebServlet({"/notify", "/notify/*", "/api/notify/*"})
public class NotifyServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (req.getServletPath().startsWith("/api/")) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("unread", NotifyService.unread(Web.meId(req)));
            Web.json(resp, Api.ok(m));
            return;
        }
        long uid = Web.meId(req);
        req.setAttribute("page", NotifyService.page(uid, Web.pageNo(req), 12));
        render(req, resp, "notify", "notify");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long uid = Web.meId(req);
        String back = req.getContextPath() + "/notify";
        switch (sub(req)) {
            case "/read" -> act(req, resp, null, back,
                    () -> NotifyService.markRead(id(req), uid));
            case "/readAll" -> act(req, resp, "已全部标记为已读", back,
                    () -> NotifyService.markAllRead(uid));
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}

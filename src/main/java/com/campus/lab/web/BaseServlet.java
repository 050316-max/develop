package com.campus.lab.web;

import com.campus.lab.common.BizException;
import com.campus.lab.common.DbException;
import com.campus.lab.common.Row;
import com.campus.lab.common.Web;
import com.campus.lab.service.NotifyService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * 控制器基类：统一视图渲染、闪存提示、异常兜底。
 *
 * <p>页面渲染统一走 /WEB-INF/views/ 下的 JSP，浏览器无法直接访问，
 * 保证所有页面都经过鉴权过滤器与控制器准备的数据。</p>
 */
public abstract class BaseServlet extends HttpServlet {

    protected static final int DEFAULT_PAGE_SIZE = 10;

    /** 去掉 contextPath 后的路径："" → "/"。 */
    protected String sub(HttpServletRequest req) {
        String p = req.getPathInfo();
        return p == null || p.isEmpty() ? "/" : p;
    }

    protected void render(HttpServletRequest req, HttpServletResponse resp, String view, String nav)
            throws ServletException, IOException {
        Row me = Web.me(req);
        req.setAttribute("me", me);
        req.setAttribute("nav", nav == null ? "" : nav);
        req.setAttribute("ctx", req.getContextPath());
        req.setAttribute("unread", me == null ? 0L : NotifyService.unread(me.lng("id")));
        req.setAttribute("appName", getServletContext().getAttribute("appName"));

        HttpSession session = req.getSession(false);
        if (session != null) {
            Object flash = session.getAttribute(Web.SESSION_FLASH);
            if (flash != null) {
                req.setAttribute("flash", flash);
                session.removeAttribute(Web.SESSION_FLASH);
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    protected void redirect(HttpServletResponse resp, String url) throws IOException {
        resp.sendRedirect(url);
    }

    /** 动作体：允许抛受检异常，由 act() 统一处理。 */
    @FunctionalInterface
    public interface Action {
        void run() throws Exception;
    }

    protected void act(HttpServletRequest req, HttpServletResponse resp, String okMsg, String url, Action body)
            throws IOException {
        act(req, resp, okMsg, url, url, body);
    }

    /** 执行写操作：成功→提示+跳转；业务异常→错误提示+跳回。 */
    protected void act(HttpServletRequest req, HttpServletResponse resp, String okMsg,
                       String okUrl, String errUrl, Action body) throws IOException {
        try {
            body.run();
            if (okMsg != null) {
                Web.flashOk(req, okMsg);
            }
            resp.sendRedirect(okUrl);
        } catch (BizException e) {
            Web.flashErr(req, e.getMessage());
            resp.sendRedirect(errUrl);
        } catch (DbException e) {
            getServletContext().log("数据库操作失败", e);
            Web.flashErr(req, "数据操作失败，请稍后重试");
            resp.sendRedirect(errUrl);
        } catch (Exception e) {
            getServletContext().log("操作异常", e);
            Web.flashErr(req, "操作失败：" + e.getMessage());
            resp.sendRedirect(errUrl);
        }
    }

    protected long id(HttpServletRequest req) {
        return Web.l(req, "id", 0L);
    }

    protected void notFound(HttpServletRequest req, HttpServletResponse resp, String what)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        req.setAttribute("errorCode", 404);
        req.setAttribute("errorMessage", what + "不存在或已被删除");
        render(req, resp, "error", "");
    }
}

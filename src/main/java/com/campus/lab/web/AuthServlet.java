package com.campus.lab.web;

import com.campus.lab.common.BizException;
import com.campus.lab.common.Row;
import com.campus.lab.common.Web;
import com.campus.lab.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/** 登录 / 注销 / 注册。 */
@WebServlet({"/login", "/logout", "/register"})
public class AuthServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();

        if ("/logout".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            redirect(resp, req.getContextPath() + "/login");
            return;
        }

        if (Web.loggedIn(req)) {
            redirect(resp, req.getContextPath() + "/home");
            return;
        }

        req.setAttribute("next", Web.p(req, "next"));
        if ("/register".equals(path)) {
            render(req, resp, "auth/register", "");
        } else {
            render(req, resp, "auth/login", "");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/register".equals(req.getServletPath())) {
            register(req, resp);
        } else {
            login(req, resp);
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = Web.p(req, "username");
        String password = req.getParameter("password");
        try {
            Row user = AuthService.login(username, password);
            // 防会话固定：登录成功后换一个新的 session id
            HttpSession old = req.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute(Web.SESSION_USER, user);
            session.setMaxInactiveInterval(60 * 60);

            String next = Web.p(req, "next");
            String target = req.getContextPath() + "/home";
            if (next.startsWith("/") && !next.startsWith("//") && !next.contains("\\")) {
                target = req.getContextPath() + next;
            }
            redirect(resp, target);
        } catch (BizException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            req.setAttribute("next", Web.p(req, "next"));
            render(req, resp, "auth/login", "");
        }
    }

    private void register(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = Web.p(req, "username");
        String realName = Web.p(req, "realName");
        String studentNo = Web.p(req, "studentNo");
        String phone = Web.p(req, "phone");
        String email = Web.p(req, "email");
        try {
            Row user = AuthService.register(username, req.getParameter("password"),
                    req.getParameter("confirm"), realName, studentNo, phone, email);
            HttpSession session = req.getSession(true);
            session.setAttribute(Web.SESSION_USER, user);
            session.setMaxInactiveInterval(60 * 60);
            Web.flashOk(req, "注册成功，欢迎使用");
            redirect(resp, req.getContextPath() + "/home");
        } catch (BizException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            req.setAttribute("realName", realName);
            req.setAttribute("studentNo", studentNo);
            req.setAttribute("phone", phone);
            req.setAttribute("email", email);
            render(req, resp, "auth/register", "");
        }
    }
}

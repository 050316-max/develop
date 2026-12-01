package com.campus.lab.filter;

import com.campus.lab.common.Api;
import com.campus.lab.common.Row;
import com.campus.lab.common.Web;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * 登录与角色校验。
 *
 * <p>白名单放行登录、注册、健康检查与静态资源；其余页面要求已登录，
 * /admin/ 下要求管理员或教师。API 请求返回 401 JSON 而不是重定向，
 * 便于前端 fetch 处理。</p>
 */
public class AuthFilter implements Filter {

    private static final Set<String> PUBLIC = Set.of("/login", "/register", "/api/health", "/favicon.ico");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.isEmpty()) {
            path = "/";
        }

        boolean isPublic = PUBLIC.contains(path) || path.startsWith("/static/")
                || path.equals("/index.jsp");
        if (isPublic) {
            chain.doFilter(request, response);
            return;
        }

        Row me = Web.me(req);
        if (me == null) {
            if (path.startsWith("/api/")) {
                Web.json(resp, HttpServletResponse.SC_UNAUTHORIZED, Api.fail(401, "登录已过期，请重新登录"));
            } else {
                String next = path + (req.getQueryString() == null ? "" : "?" + req.getQueryString());
                resp.sendRedirect(req.getContextPath() + "/login?next="
                        + URLEncoder.encode(next, StandardCharsets.UTF_8));
            }
            return;
        }

        if (path.startsWith("/admin/") && !Web.isStaff(req)) {
            if (path.startsWith("/api/")) {
                Web.json(resp, HttpServletResponse.SC_FORBIDDEN, Api.fail(403, "无权访问"));
            } else {
                Web.html(resp, HttpServletResponse.SC_FORBIDDEN,
                        "<!doctype html><meta charset='utf-8'><title>403</title>"
                                + "<div style='font-family:system-ui;padding:60px;text-align:center'>"
                                + "<h1>403 无权访问</h1><p>该页面仅管理员或教师可用。</p>"
                                + "<a href='" + req.getContextPath() + "/home'>返回工作台</a></div>");
            }
            return;
        }

        chain.doFilter(request, response);
    }
}

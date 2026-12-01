package com.campus.lab.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Servlet 层的公共小工具：会话用户、参数、闪存提示、输出。 */
public final class Web {

    public static final String SESSION_USER = "me";
    public static final String SESSION_FLASH = "flash";

    private Web() {
    }

    // ---------- 当前用户 ----------

    @SuppressWarnings("unchecked")
    public static Row me(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object v = session.getAttribute(SESSION_USER);
        return v instanceof Row r ? r : null;
    }

    public static long meId(HttpServletRequest req) {
        Row me = me(req);
        return me == null ? 0L : me.lng("id");
    }

    public static boolean loggedIn(HttpServletRequest req) {
        return me(req) != null;
    }

    public static String role(HttpServletRequest req) {
        Row me = me(req);
        return me == null ? "" : me.str("role");
    }

    public static boolean isAdmin(HttpServletRequest req) {
        return "ADMIN".equals(role(req));
    }

    /** 管理员或教师：可以审批借用、维护设备与知识库。 */
    public static boolean isStaff(HttpServletRequest req) {
        String r = role(req);
        return "ADMIN".equals(r) || "TEACHER".equals(r);
    }

    // ---------- 参数 ----------

    public static String p(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    public static String p(HttpServletRequest req, String name, String def) {
        String v = p(req, name);
        return v.isEmpty() ? def : v;
    }

    public static int i(HttpServletRequest req, String name, int def) {
        return Str.toInt(p(req, name), def);
    }

    public static long l(HttpServletRequest req, String name, long def) {
        return Str.toLong(p(req, name), def);
    }

    public static int pageNo(HttpServletRequest req) {
        return Math.max(1, i(req, "page", 1));
    }

    public static int pageSize(HttpServletRequest req, int def) {
        int v = i(req, "size", def);
        return Math.min(100, Math.max(1, v));
    }

    // ---------- 闪存提示（POST-Redirect-GET 后显示一次） ----------

    public static void flash(HttpServletRequest req, String msg) {
        flash(req, msg, "ok");
    }

    public static void flash(HttpServletRequest req, String msg, String type) {
        Map<String, String> f = new LinkedHashMap<>();
        f.put("msg", msg);
        f.put("type", type);
        req.getSession(true).setAttribute(SESSION_FLASH, f);
    }

    public static void flashOk(HttpServletRequest req, String msg) {
        flash(req, msg, "ok");
    }

    public static void flashErr(HttpServletRequest req, String msg) {
        flash(req, msg, "err");
    }

    // ---------- 输出 ----------

    public static void redirect(HttpServletResponse resp, String location) throws IOException {
        resp.sendRedirect(location);
    }

    /** 重定向并带上提示（把提示写入 session，下一个页面消费）。 */
    public static void redirect(HttpServletRequest req, HttpServletResponse resp, String location, String msg)
            throws IOException {
        flash(req, msg);
        resp.sendRedirect(location);
    }

    public static void redirectErr(HttpServletRequest req, HttpServletResponse resp, String location, String msg)
            throws IOException {
        flash(req, msg, "err");
        resp.sendRedirect(location);
    }

    public static void json(HttpServletResponse resp, String body) throws IOException {
        json(resp, HttpServletResponse.SC_OK, body);
    }

    public static void json(HttpServletResponse resp, int status, String body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        try (PrintWriter out = resp.getWriter()) {
            out.write(body);
        }
    }

    public static void html(HttpServletResponse resp, int status, String body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.write(body);
        }
    }

    public static void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws IOException, jakarta.servlet.ServletException {
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
    }

    public static String ctx(HttpServletRequest req) {
        return req.getContextPath();
    }

    public static String url(String path, String... kv) {
        StringBuilder sb = new StringBuilder(path);
        boolean first = true;
        for (int i = 0; i + 1 < kv.length; i += 2) {
            if (kv[i + 1] == null || kv[i + 1].isEmpty()) {
                continue;
            }
            sb.append(first ? '?' : '&');
            first = false;
            sb.append(URLEncoder.encode(kv[i], StandardCharsets.UTF_8))
                    .append('=')
                    .append(URLEncoder.encode(kv[i + 1], StandardCharsets.UTF_8));
        }
        return sb.toString();
    }

    /** 只允许站内跳转，防止开放重定向。 */
    public static String safeNext(String next, String fallback) {
        if (Str.blank(next)) {
            return fallback;
        }
        String v = next.trim();
        if (v.startsWith("/") && !v.startsWith("//") && !v.contains("\\")) {
            return v;
        }
        return fallback;
    }
}

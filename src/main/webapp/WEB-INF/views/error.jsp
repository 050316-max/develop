<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" isErrorPage="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<%
    Object c = request.getAttribute("errorCode");
    if (c == null) {
        c = request.getAttribute("jakarta.servlet.error.status_code");
    }
    Object m = request.getAttribute("errorMessage");
    if (m == null) {
        m = request.getAttribute("jakarta.servlet.error.message");
    }
    if (c == null) {
        c = 500;
    }
    request.setAttribute("code", c);
    request.setAttribute("msg", m == null || String.valueOf(m).isBlank() ? "页面走丢了，或者你没有访问权限" : m);
%>
<!doctype html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>出错了 · 校园实验设备借用平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body class="auth-body">
<div class="auth-card" style="text-align:center">
    <div style="font-size:56px;font-weight:800;letter-spacing:-2px;color:#4f46e5">${code}</div>
    <div class="auth-title" style="margin-top:6px">出了点问题</div>
    <p class="muted" style="margin:14px 0 22px">${lab:esc(msg)}</p>
    <div class="flex" style="justify-content:center">
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/home">返回工作台</a>
        <a class="btn" href="${pageContext.request.contextPath}/equip">设备借用</a>
    </div>
</div>
</body>
</html>

<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<!doctype html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>登录 · 校园实验设备借用平台</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body class="auth-body">
<div class="auth-card">
    <div class="auth-brand">
        <div class="brand-mark">LAB</div>
        <div>
            <div class="auth-title">校园实验设备借用平台</div>
            <div class="small muted">企业知识库 · 智能问答后台</div>
        </div>
    </div>

    <div class="auth-sub">使用学号/工号账号登录，办理设备借用与归还</div>

    <lab:if test="${not empty error}">
        <div class="alert alert-error">${lab:esc(error)}</div>
    </lab:if>

    <form method="post" action="${ctx}/login" autocomplete="on">
        <input type="hidden" name="next" value="${lab:esc(next)}">
        <div class="field">
            <label for="username">用户名</label>
            <input class="input" id="username" name="username" value="${lab:esc(username)}"
                   placeholder="如 student1" required autofocus>
        </div>
        <div class="field">
            <label for="password">密码</label>
            <input class="input" id="password" name="password" type="password"
                   placeholder="请输入密码" required>
        </div>
        <button class="btn btn-primary btn-block" type="submit">登 录</button>
    </form>

    <div class="auth-foot">
        还没有账号？<a href="${ctx}/register">注册学生账号</a>
    </div>

    <div class="auth-tip">
        演示账号（密码均为 <code>123456</code>）：<br>
        管理员 <code>admin</code> · 教师 <code>teacher1</code> · 学生 <code>student1</code>
    </div>
</div>
</body>
</html>

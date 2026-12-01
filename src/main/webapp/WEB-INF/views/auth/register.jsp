<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<!doctype html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>注册 · 校园实验设备借用平台</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body class="auth-body">
<div class="auth-card">
    <div class="auth-brand">
        <div class="brand-mark">LAB</div>
        <div>
            <div class="auth-title">注册学生账号</div>
            <div class="small muted">教师与管理员账号请联系实验中心开通</div>
        </div>
    </div>

    <lab:if test="${not empty error}">
        <div class="alert alert-error">${lab:esc(error)}</div>
    </lab:if>

    <form method="post" action="${ctx}/register">
        <div class="field">
            <label for="username">用户名</label>
            <input class="input" id="username" name="username" value="${lab:esc(username)}"
                   placeholder="3~20 位字母、数字或下划线" required>
        </div>
        <div class="field">
            <label for="realName">真实姓名</label>
            <input class="input" id="realName" name="realName" value="${lab:esc(realName)}" required>
        </div>
        <div class="field">
            <label for="studentNo">学号</label>
            <input class="input" id="studentNo" name="studentNo" value="${lab:esc(studentNo)}"
                   placeholder="如 2023010101">
        </div>
        <div class="field">
            <label for="phone">手机号</label>
            <input class="input" id="phone" name="phone" value="${lab:esc(phone)}">
        </div>
        <div class="field">
            <label for="email">邮箱</label>
            <input class="input" id="email" name="email" type="email" value="${lab:esc(email)}">
        </div>
        <div class="field">
            <label for="password">密码</label>
            <input class="input" id="password" name="password" type="password"
                   placeholder="至少 6 位" required>
        </div>
        <div class="field">
            <label for="confirm">确认密码</label>
            <input class="input" id="confirm" name="confirm" type="password" required>
        </div>
        <button class="btn btn-primary btn-block" type="submit">注册并登录</button>
    </form>

    <div class="auth-foot">
        已有账号？<a href="${ctx}/login">返回登录</a>
    </div>
</div>
</body>
</html>

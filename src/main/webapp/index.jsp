<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %><%
    // 首页跳转到工作台；未登录时由鉴权过滤器转到登录页
    response.sendRedirect(request.getContextPath() + "/home");
%>

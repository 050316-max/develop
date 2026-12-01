<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "知识维护"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">知识维护</div>
        <div class="page-desc">共 ${page.total} 篇 · 发布后立即进入智能问答索引</div>
    </div>
    <div class="right">
        <a class="btn" href="${ctx}/kb">前台查看</a>
        <a class="btn btn-primary" href="${ctx}/admin/kb/edit">写新文章</a>
    </div>
</div>

<div class="card">
    <div class="toolbar">
        <form class="flex grow" method="get" action="${ctx}/admin/kb">
            <div class="search" style="flex:1">
                <input class="input" type="search" name="kw" value="${lab:esc(kw)}" placeholder="搜索标题、摘要或标签">
            </div>
            <select class="select" name="category" style="width:140px">
                <option value="">全部分类</option>
                <lab:forEach items="${categories}" var="c">
                    <option value="${c.name}" ${category == c.name ? 'selected' : ''}>${lab:esc(c.name)}</option>
                </lab:forEach>
            </select>
            <select class="select" name="status" style="width:120px">
                <option value="">全部状态</option>
                <option value="PUBLISHED" ${status == 'PUBLISHED' ? 'selected' : ''}>已发布</option>
                <option value="DRAFT" ${status == 'DRAFT' ? 'selected' : ''}>草稿</option>
            </select>
            <button class="btn btn-primary" type="submit">筛选</button>
            <a class="btn btn-ghost" href="${ctx}/admin/kb">重置</a>
        </form>
    </div>

    <lab:if test="${empty page.rows}">
        <div class="empty"><div class="big">📝</div>还没有文章</div>
    </lab:if>

    <lab:if test="${not empty page.rows}">
        <div class="table-wrap">
            <table class="table">
                <thead>
                <tr>
                    <th>标题</th>
                    <th>分类</th>
                    <th>状态</th>
                    <th class="num">阅读</th>
                    <th>更新时间</th>
                    <th class="right">操作</th>
                </tr>
                </thead>
                <tbody>
                <lab:forEach items="${page.rows}" var="a">
                    <tr>
                        <td>
                            <div class="strong">
                                <a href="${ctx}/kb/detail?id=${a.id}" target="_blank">${lab:esc(a.title)}</a>
                            </div>
                            <div class="muted small">${lab:cut(a.summary, 46)}</div>
                        </td>
                        <td>${lab:esc(a.category)}</td>
                        <td><span class="badge ${lab:cls(a.status)}">${lab:astatus(a.status)}</span></td>
                        <td class="num">${a.views}</td>
                        <td class="num muted small">${lab:dt(a.updated_at)}</td>
                        <td class="right nowrap">
                            <a class="btn btn-sm" href="${ctx}/admin/kb/edit?id=${a.id}">编辑</a>
                            <form method="post" action="${ctx}/admin/kb/delete" style="display:inline">
                                <input type="hidden" name="id" value="${a.id}">
                                <button class="btn btn-sm btn-danger" type="submit"
                                        data-confirm="确认删除《${lab:esc(a.title)}》？该操作不可恢复。">删除</button>
                            </form>
                        </td>
                    </tr>
                </lab:forEach>
                </tbody>
            </table>
        </div>
        <lab:pager page="${page}"/>
    </lab:if>
</div>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

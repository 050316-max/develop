<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "消息通知"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">消息通知</div>
        <div class="page-desc">共 ${page.total} 条 · 未读 ${unread} 条</div>
    </div>
    <div class="right">
        <lab:if test="${unread > 0}">
            <form method="post" action="${ctx}/notify/readAll" style="display:inline">
                <button class="btn" type="submit">全部标记已读</button>
            </form>
        </lab:if>
    </div>
</div>

<div class="card">
    <lab:if test="${empty page.rows}">
        <div class="empty"><div class="big">🔔</div>暂时没有通知</div>
    </lab:if>

    <lab:if test="${not empty page.rows}">
        <div class="table-wrap">
            <table class="table">
                <thead>
                <tr>
                    <th style="width:110px">类型</th>
                    <th>内容</th>
                    <th style="width:150px">时间</th>
                    <th class="right" style="width:100px">操作</th>
                </tr>
                </thead>
                <tbody>
                <lab:forEach items="${page.rows}" var="n">
                    <tr>
                        <td>
                            <span class="badge ${n.read_flag == 1 ? 'cancelled' : 'approved'}">${lab:ntype(n.type)}</span>
                        </td>
                        <td>
                            <div class="strong">
                                <lab:if test="${n.read_flag == 0}">
                                    <span style="display:inline-block;width:6px;height:6px;border-radius:50%;background:#ef4444;margin-right:6px;vertical-align:middle"></span>
                                </lab:if>
                                ${lab:esc(n.title)}
                            </div>
                            <div class="muted small">${lab:esc(n.content)}</div>
                        </td>
                        <td class="muted small num">${lab:dt(n.created_at)}
                            <div>${lab:ago(n.created_at)}</div>
                        </td>
                        <td class="right nowrap">
                            <lab:if test="${not empty n.link}">
                                <a class="btn btn-sm" href="${ctx}${n.link}">查看</a>
                            </lab:if>
                            <lab:if test="${n.read_flag == 0}">
                                <form method="post" action="${ctx}/notify/read" style="display:inline">
                                    <input type="hidden" name="id" value="${n.id}">
                                    <button class="btn btn-sm btn-ghost" type="submit">已读</button>
                                </form>
                            </lab:if>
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

<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "我的借用"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">我的借用</div>
        <div class="page-desc">进行中 ${activeCount} 笔（上限 3 笔）· 逾期将按 1 元/天/台 计罚金</div>
    </div>
    <div class="right">
        <a class="btn btn-primary" href="${ctx}/equip">再借一台</a>
    </div>
</div>

<div class="card">
    <div class="toolbar">
        <form class="flex grow" method="get" action="${ctx}/borrow/my">
            <div class="search" style="flex:1">
                <input class="input" type="search" name="kw" value="${lab:esc(kw)}"
                       placeholder="搜索设备名称或借用单号">
            </div>
            <lab:if test="${not empty status}">
                <input type="hidden" name="status" value="${lab:esc(status)}">
            </lab:if>
            <button class="btn btn-primary" type="submit">搜索</button>
            <lab:if test="${not empty kw}">
                <a class="btn btn-ghost" href="${ctx}/borrow/my">清除</a>
            </lab:if>
        </form>
    </div>

    <div class="chips">
        <a class="chip ${empty status ? 'active' : ''}" href="${ctx}/borrow/my">
            全部<span class="n">${statusCounts.PENDING + statusCounts.APPROVED + statusCounts.BORROWED
                    + statusCounts.OVERDUE + statusCounts.RETURNED + statusCounts.REJECTED + statusCounts.CANCELLED}</span>
        </a>
        <a class="chip ${status == 'PENDING' ? 'active' : ''}" href="${ctx}/borrow/my?status=PENDING">
            待审批<span class="n">${statusCounts.PENDING}</span>
        </a>
        <a class="chip ${status == 'APPROVED' ? 'active' : ''}" href="${ctx}/borrow/my?status=APPROVED">
            待领取<span class="n">${statusCounts.APPROVED}</span>
        </a>
        <a class="chip ${status == 'BORROWED' ? 'active' : ''}" href="${ctx}/borrow/my?status=BORROWED">
            借用中<span class="n">${statusCounts.BORROWED}</span>
        </a>
        <a class="chip ${status == 'OVERDUE' ? 'active' : ''}" href="${ctx}/borrow/my?status=OVERDUE">
            已逾期<span class="n">${statusCounts.OVERDUE}</span>
        </a>
        <a class="chip ${status == 'RETURNED' ? 'active' : ''}" href="${ctx}/borrow/my?status=RETURNED">
            已归还<span class="n">${statusCounts.RETURNED}</span>
        </a>
        <a class="chip ${status == 'REJECTED' ? 'active' : ''}" href="${ctx}/borrow/my?status=REJECTED">
            已驳回<span class="n">${statusCounts.REJECTED}</span>
        </a>
    </div>
</div>

<div class="card">
    <lab:if test="${empty page.rows}">
        <div class="empty"><div class="big">📄</div>这里还没有借用记录</div>
    </lab:if>

    <lab:if test="${not empty page.rows}">
        <div class="table-wrap">
            <table class="table">
                <thead>
                <tr>
                    <th>借用单号</th>
                    <th>设备</th>
                    <th class="num">数量</th>
                    <th>开始时间</th>
                    <th>应还时间</th>
                    <th>状态</th>
                    <th class="right">操作</th>
                </tr>
                </thead>
                <tbody>
                <lab:forEach items="${page.rows}" var="b">
                    <tr>
                        <td class="mono muted">${lab:esc(b.borrow_no)}</td>
                        <td>
                            <a href="${ctx}/equip/detail?id=${b.equipment_id}">${lab:esc(b.equipment_name)}</a>
                            <div class="muted small mono">${lab:esc(b.equipment_code)}</div>
                        </td>
                        <td class="num">${b.quantity} ${lab:esc(b.unit)}</td>
                        <td class="num">${lab:dt(b.start_time)}</td>
                        <td class="num">
                            ${lab:dt(b.due_time)}
                            <lab:if test="${b.status == 'BORROWED' or b.status == 'OVERDUE'}">
                                <div class="muted small">
                                    <lab:if test="${lab:overdue(b.due_time)}">已逾期 ${b.overdue_days} 天</lab:if>
                                    <lab:if test="${not lab:overdue(b.due_time)}">剩 ${lab:remain(b.due_time)} 天</lab:if>
                                </div>
                            </lab:if>
                        </td>
                        <td><span class="badge ${lab:cls(b.status)}">${lab:bstatus(b.status)}</span></td>
                        <td class="right nowrap">
                            <a class="btn btn-sm" href="${ctx}/borrow/detail?id=${b.id}">详情</a>
                            <lab:if test="${b.status == 'PENDING'}">
                                <form method="post" action="${ctx}/borrow/cancel" style="display:inline">
                                    <input type="hidden" name="id" value="${b.id}">
                                    <button class="btn btn-sm btn-danger" type="submit"
                                            data-confirm="确认取消这条借用申请？">取消</button>
                                </form>
                            </lab:if>
                            <lab:if test="${b.status == 'BORROWED' or b.status == 'OVERDUE'}">
                                <form method="post" action="${ctx}/borrow/return" style="display:inline">
                                    <input type="hidden" name="id" value="${b.id}">
                                    <button class="btn btn-sm btn-primary" type="submit"
                                            data-confirm="确认已把设备归还到实验室？">归还</button>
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

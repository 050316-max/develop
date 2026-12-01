<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "审批中心"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">审批中心</div>
        <div class="page-desc">共 ${page.total} 条记录 · 当前逾期 ${overdueCount} 笔</div>
    </div>
    <div class="right">
        <a class="btn" href="${ctx}/admin/stats">数据统计</a>
    </div>
</div>

<div class="card">
    <div class="toolbar">
        <form class="flex grow" method="get" action="${ctx}/admin/borrow">
            <div class="search" style="flex:1">
                <input class="input" type="search" name="kw" value="${lab:esc(kw)}"
                       placeholder="搜索设备、借用单号或借用人">
            </div>
            <lab:if test="${not empty status}">
                <input type="hidden" name="status" value="${lab:esc(status)}">
            </lab:if>
            <button class="btn btn-primary" type="submit">搜索</button>
            <lab:if test="${not empty kw}">
                <a class="btn btn-ghost" href="${ctx}/admin/borrow?status=${lab:esc(status)}">清除</a>
            </lab:if>
        </form>
    </div>

    <div class="chips">
        <a class="chip ${empty status ? 'active' : ''}" href="${ctx}/admin/borrow">全部</a>
        <a class="chip ${status == 'PENDING' ? 'active' : ''}" href="${ctx}/admin/borrow?status=PENDING">
            待审批<span class="n">${statusCounts.PENDING}</span>
        </a>
        <a class="chip ${status == 'APPROVED' ? 'active' : ''}" href="${ctx}/admin/borrow?status=APPROVED">
            待领取<span class="n">${statusCounts.APPROVED}</span>
        </a>
        <a class="chip ${status == 'BORROWED' ? 'active' : ''}" href="${ctx}/admin/borrow?status=BORROWED">
            借用中<span class="n">${statusCounts.BORROWED}</span>
        </a>
        <a class="chip ${status == 'OVERDUE' ? 'active' : ''}" href="${ctx}/admin/borrow?status=OVERDUE">
            已逾期<span class="n">${statusCounts.OVERDUE}</span>
        </a>
        <a class="chip ${status == 'RETURNED' ? 'active' : ''}" href="${ctx}/admin/borrow?status=RETURNED">
            已归还<span class="n">${statusCounts.RETURNED}</span>
        </a>
        <a class="chip ${status == 'REJECTED' ? 'active' : ''}" href="${ctx}/admin/borrow?status=REJECTED">
            已驳回<span class="n">${statusCounts.REJECTED}</span>
        </a>
    </div>
</div>

<div class="card">
    <lab:if test="${empty page.rows}">
        <div class="empty"><div class="big">✅</div>没有符合条件的借用单</div>
    </lab:if>

    <lab:if test="${not empty page.rows}">
        <div class="table-wrap">
            <table class="table">
                <thead>
                <tr>
                    <th>借用单</th>
                    <th>设备</th>
                    <th>借用人</th>
                    <th class="num">数量</th>
                    <th>应还时间</th>
                    <th>状态</th>
                    <th class="right">操作</th>
                </tr>
                </thead>
                <tbody>
                <lab:forEach items="${page.rows}" var="b">
                    <tr>
                        <td>
                            <div class="mono muted small">${lab:esc(b.borrow_no)}</div>
                            <div class="muted small">${lab:ago(b.apply_time)}</div>
                        </td>
                        <td>
                            <div class="strong">${lab:esc(b.equipment_name)}</div>
                            <div class="muted small mono">${lab:esc(b.equipment_code)}</div>
                        </td>
                        <td>
                            <div>${lab:esc(b.user_name)}</div>
                            <div class="muted small">${lab:esc(b.student_no)}</div>
                        </td>
                        <td class="num">${b.quantity}</td>
                        <td class="num">
                            ${lab:dt(b.due_time)}
                            <lab:if test="${b.status == 'OVERDUE' or (b.status == 'BORROWED' and lab:overdue(b.due_time))}">
                                <div class="small" style="color:#b91c1c">逾期 ${b.overdue_days} 天</div>
                            </lab:if>
                        </td>
                        <td><span class="badge ${lab:cls(b.status)}">${lab:bstatus(b.status)}</span></td>
                        <td class="right nowrap">
                            <lab:if test="${b.status == 'PENDING'}">
                                <form method="post" action="${ctx}/admin/borrow/approve" style="display:inline">
                                    <input type="hidden" name="id" value="${b.id}">
                                    <input type="hidden" name="backStatus" value="${lab:esc(status)}">
                                    <button class="btn btn-sm btn-primary" type="submit"
                                            data-confirm="通过后将从库存扣减，确认通过？">通过</button>
                                </form>
                                <button class="btn btn-sm btn-danger" type="button"
                                        onclick="askReject(${b.id})">驳回</button>
                            </lab:if>
                            <lab:if test="${b.status == 'APPROVED'}">
                                <form method="post" action="${ctx}/admin/borrow/issue" style="display:inline">
                                    <input type="hidden" name="id" value="${b.id}">
                                    <input type="hidden" name="backStatus" value="${lab:esc(status)}">
                                    <button class="btn btn-sm btn-primary" type="submit">确认领取</button>
                                </form>
                            </lab:if>
                            <lab:if test="${b.status == 'BORROWED' or b.status == 'OVERDUE'}">
                                <form method="post" action="${ctx}/admin/borrow/return" style="display:inline">
                                    <input type="hidden" name="id" value="${b.id}">
                                    <input type="hidden" name="backStatus" value="${lab:esc(status)}">
                                    <button class="btn btn-sm" type="submit"
                                            data-confirm="确认该设备已归还入库？">代归还</button>
                                </form>
                            </lab:if>
                            <lab:if test="${not empty b.reject_reason}">
                                <span class="muted small">${lab:cut(b.reject_reason, 12)}</span>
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

<form id="rejectForm" method="post" action="${ctx}/admin/borrow/reject" style="display:none">
    <input type="hidden" name="id" id="rejectId">
    <input type="hidden" name="reason" id="rejectReason">
    <input type="hidden" name="backStatus" value="${lab:esc(status)}">
</form>

<script>
    function askReject(id) {
        var reason = window.prompt('请填写驳回原因（可留空）：', '不符合借用条件');
        if (reason === null) return;
        document.getElementById('rejectId').value = id;
        document.getElementById('rejectReason').value = reason;
        document.getElementById('rejectForm').submit();
    }
</script>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

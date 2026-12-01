<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "借用详情"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">${lab:esc(b.equipment_name)}</div>
        <div class="page-desc">
            借用单 <span class="mono">${lab:esc(b.borrow_no)}</span>
            · <span class="badge ${lab:cls(b.status)}">${lab:bstatus(b.status)}</span>
        </div>
    </div>
    <div class="right">
        <a class="btn" href="${ctx}/borrow/my">返回</a>
    </div>
</div>

<div class="row">
    <div class="col">
        <div class="card">
            <div class="card-head"><div class="card-title">借用信息</div></div>
            <dl class="kv">
                <dt>借用设备</dt>
                <dd>${lab:esc(b.equipment_name)}（<span class="mono">${lab:esc(b.equipment_code)}</span>）</dd>
                <dt>借用数量</dt>
                <dd>${b.quantity} ${lab:esc(b.unit)}</dd>
                <dt>借用人</dt>
                <dd>${lab:esc(b.user_name)}（${lab:esc(b.username)}）</dd>
                <dt>借用用途</dt>
                <dd>${lab:esc(b.purpose)}</dd>
                <dt>开始时间</dt>
                <dd>${lab:dt(b.start_time)}</dd>
                <dt>应还时间</dt>
                <dd>
                    ${lab:dt(b.due_time)}
                    <lab:if test="${b.status == 'BORROWED' or b.status == 'OVERDUE'}">
                        <span class="muted small">（
                        <lab:if test="${lab:overdue(b.due_time)}">已逾期 ${b.overdue_days} 天</lab:if>
                        <lab:if test="${not lab:overdue(b.due_time)}">剩 ${lab:remain(b.due_time)} 天</lab:if>
                        ）</span>
                    </lab:if>
                </dd>
                <dt>实际归还</dt>
                <dd>${empty b.return_time ? '—' : lab:dt(b.return_time)}</dd>
                <dt>逾期天数</dt>
                <dd>${b.overdue_days} 天</dd>
                <dt>罚金</dt>
                <dd>${lab:money(b.fine)} 元</dd>
                <lab:if test="${not empty b.reject_reason}">
                    <dt>驳回原因</dt>
                    <dd class="muted">${lab:esc(b.reject_reason)}</dd>
                </lab:if>
            </dl>

            <div class="divider"></div>
            <div class="flex">
                <lab:if test="${b.status == 'PENDING'}">
                    <form method="post" action="${ctx}/borrow/cancel">
                        <input type="hidden" name="id" value="${b.id}">
                        <button class="btn btn-danger" type="submit" data-confirm="确认取消这条申请？">取消申请</button>
                    </form>
                </lab:if>
                <lab:if test="${b.status == 'BORROWED' or b.status == 'OVERDUE'}">
                    <form method="post" action="${ctx}/borrow/return">
                        <input type="hidden" name="id" value="${b.id}">
                        <button class="btn btn-primary" type="submit" data-confirm="确认已归还设备？">归还设备</button>
                    </form>
                </lab:if>
                <lab:if test="${b.status == 'APPROVED'}">
                    <span class="muted">审批已通过，请到实验室领取设备，管理员确认领取后开始计时。</span>
                </lab:if>
            </div>
        </div>
    </div>

    <div class="col" style="max-width:360px;flex:0 0 360px">
        <div class="card">
            <div class="card-head"><div class="card-title">进度</div></div>
            <div class="timeline">
                <div class="tl-item done">
                    <div class="t">提交申请</div>
                    <div class="d">${lab:dt(b.apply_time)}</div>
                </div>
                <div class="tl-item ${b.status == 'PENDING' ? '' : 'done'}">
                    <div class="t">
                        <lab:if test="${b.status == 'REJECTED'}">审批驳回</lab:if>
                        <lab:if test="${b.status != 'REJECTED'}">审批</lab:if>
                    </div>
                    <div class="d">
                        <lab:if test="${empty b.approve_time}">等待审批</lab:if>
                        <lab:if test="${not empty b.approve_time}">
                            ${lab:dt(b.approve_time)}
                            <lab:if test="${not empty b.approver_name}"> · ${lab:esc(b.approver_name)}</lab:if>
                        </lab:if>
                    </div>
                </div>
                <div class="tl-item ${b.status == 'BORROWED' or b.status == 'OVERDUE' or b.status == 'RETURNED' ? 'done' : ''}">
                    <div class="t">领取设备</div>
                    <div class="d">${empty b.start_time ? '—' : lab:dt(b.start_time)}</div>
                </div>
                <div class="tl-item ${b.status == 'RETURNED' ? 'done' : ''}">
                    <div class="t">归还入库</div>
                    <div class="d">${empty b.return_time ? '—' : lab:dt(b.return_time)}</div>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

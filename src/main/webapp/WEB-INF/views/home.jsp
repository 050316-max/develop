<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "工作台"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">你好，${lab:esc(me.real_name)}</div>
        <div class="page-desc">${today} · ${lab:role(me.role)} · 这是你的实验设备工作台</div>
    </div>
    <div class="right">
        <a class="btn" href="${ctx}/qa">问一下助手</a>
        <a class="btn btn-primary" href="${ctx}/equip">去借设备</a>
    </div>
</div>

<div class="stats">
    <div class="stat accent">
        <div class="label">在册设备</div>
        <div class="value">${ov.equipmentTotal}</div>
        <div class="hint">共 ${ov.qtyTotal} 台件</div>
        <span class="ico">📦</span>
    </div>
    <div class="stat ok">
        <div class="label">当前可借</div>
        <div class="value">${ov.qtyAvailable}</div>
        <div class="hint">在借 ${ov.qtyBorrowed} 台件</div>
        <span class="ico">✅</span>
    </div>
    <div class="stat warn">
        <div class="label">待审批</div>
        <div class="value">${ov.pending}</div>
        <div class="hint">需要处理的借用申请</div>
        <span class="ico">🕒</span>
    </div>
    <div class="stat danger">
        <div class="label">逾期未还</div>
        <div class="value">${ov.overdue}</div>
        <div class="hint">累计罚金 ${lab:money(ov.fineTotal)} 元</div>
        <span class="ico">⚠️</span>
    </div>
</div>

<div class="row mt16">
    <div class="col">
        <div class="card">
            <div class="card-head">
                <div class="card-title">我的进行中借用</div>
                <div class="right"><a class="btn btn-sm" href="${ctx}/borrow/my">全部记录</a></div>
            </div>
            <lab:if test="${empty myBorrows}">
                <div class="empty">
                    <div class="big">📭</div>
                    暂无进行中的借用，去<a href="${ctx}/equip">设备借用</a>看看吧
                </div>
            </lab:if>
            <lab:if test="${not empty myBorrows}">
                <div class="table-wrap">
                    <table class="table">
                        <thead>
                        <tr>
                            <th>设备</th>
                            <th>数量</th>
                            <th>应还时间</th>
                            <th>状态</th>
                        </tr>
                        </thead>
                        <tbody>
                        <lab:forEach items="${myBorrows}" var="b">
                            <tr>
                                <td>
                                    <div class="strong">${lab:esc(b.equipment_name)}</div>
                                    <div class="muted small mono">${lab:esc(b.borrow_no)}</div>
                                </td>
                                <td class="num">${b.quantity}</td>
                                <td class="num ${lab:overdue(b.due_time) ? 'muted' : ''}">${lab:dt(b.due_time)}</td>
                                <td><span class="badge ${lab:cls(b.status)}">${lab:bstatus(b.status)}</span></td>
                            </tr>
                        </lab:forEach>
                        </tbody>
                    </table>
                </div>
            </lab:if>
        </div>

        <div class="card">
            <div class="card-head">
                <div class="card-title">推荐提问</div>
                <div class="right"><a class="btn btn-sm" href="${ctx}/qa">进入智能问答</a></div>
            </div>
            <div class="suggest">
                <lab:forEach items="${suggestions}" var="s">
                    <form method="get" action="${ctx}/qa" style="display:inline">
                        <button type="submit" name="q" value="${lab:esc(s)}">${lab:esc(s)}</button>
                    </form>
                </lab:forEach>
            </div>
            <div class="muted small">
                答案来自知识库检索；配置大模型接口后由模型基于检索资料归纳。
            </div>
        </div>
    </div>

    <div class="col">
        <lab:if test="${me.role == 'ADMIN' or me.role == 'TEACHER'}">
            <div class="card">
                <div class="card-head">
                    <div class="card-title">待审批申请</div>
                    <div class="right"><a class="btn btn-sm btn-soft" href="${ctx}/admin/borrow?status=PENDING">去审批</a></div>
                </div>
                <lab:if test="${empty pendingList}">
                    <div class="empty"><div class="big">🎉</div>没有待审批的申请</div>
                </lab:if>
                <ul class="list-clean">
                    <lab:forEach items="${pendingList}" var="b">
                        <li>
                            <span class="dot"></span>
                            <div style="flex:1">
                                <div class="strong">${lab:esc(b.equipment_name)} × ${b.quantity}</div>
                                <div class="muted small">${lab:esc(b.user_name)} · 申请于 ${lab:ago(b.apply_time)}</div>
                            </div>
                        </li>
                    </lab:forEach>
                </ul>
            </div>

            <div class="card">
                <div class="card-head">
                    <div class="card-title">逾期预警</div>
                    <div class="right"><a class="btn btn-sm" href="${ctx}/admin/borrow?status=OVERDUE">全部</a></div>
                </div>
                <lab:if test="${empty overdueList}">
                    <div class="empty"><div class="big">👍</div>暂无逾期设备</div>
                </lab:if>
                <ul class="list-clean">
                    <lab:forEach items="${overdueList}" var="b">
                        <li>
                            <span class="dot" style="background:#fca5a5"></span>
                            <div style="flex:1">
                                <div class="strong">${lab:esc(b.equipment_name)} × ${b.quantity}</div>
                                <div class="muted small">${lab:esc(b.user_name)} · 应还 ${lab:dt(b.due_time)}</div>
                            </div>
                            <span class="badge overdue">逾期 ${b.overdue_days} 天</span>
                        </li>
                    </lab:forEach>
                </ul>
            </div>
        </lab:if>

        <lab:if test="${me.role == 'STUDENT'}">
            <div class="card">
                <div class="card-head">
                    <div class="card-title">最新通知</div>
                    <div class="right"><a class="btn btn-sm" href="${ctx}/notify">全部</a></div>
                </div>
                <lab:if test="${empty notices}">
                    <div class="empty"><div class="big">🔔</div>暂时没有新通知</div>
                </lab:if>
                <ul class="list-clean">
                    <lab:forEach items="${notices}" var="n">
                        <li>
                            <span class="dot"></span>
                            <div style="flex:1">
                                <div class="strong">${lab:esc(n.title)}</div>
                                <div class="muted small">${lab:ntype(n.type)} · ${lab:ago(n.created_at)}</div>
                            </div>
                        </li>
                    </lab:forEach>
                </ul>
            </div>
        </lab:if>

        <div class="card">
            <div class="card-head">
                <div class="card-title">热门知识</div>
                <div class="right"><a class="btn btn-sm" href="${ctx}/kb">知识库</a></div>
            </div>
            <ul class="list-clean">
                <lab:forEach items="${hotArticles}" var="a">
                    <li>
                        <span class="dot"></span>
                        <div style="flex:1">
                            <a href="${ctx}/kb/detail?id=${a.id}">${lab:esc(a.title)}</a>
                            <div class="muted small">${a.views} 次阅读</div>
                        </div>
                    </li>
                </lab:forEach>
            </ul>
        </div>
    </div>
</div>

<lab:if test="${me.role == 'ADMIN' or me.role == 'TEACHER'}">
    <div class="card">
        <div class="card-head">
            <div class="card-title">近 6 个月借用趋势</div>
            <div class="right"><a class="btn btn-sm" href="${ctx}/admin/stats">数据统计</a></div>
        </div>
        <div class="trend">
            <lab:forEach items="${trend}" var="t">
                <div class="col">
                    <b>${t.value}</b>
                    <div class="bar-v" style="height:${lab:pct(t.value, lab:max(trend, 'value'))}%"></div>
                    <small>${t.label}</small>
                </div>
            </lab:forEach>
        </div>
    </div>
</lab:if>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

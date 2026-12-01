<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "数据统计"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">数据统计</div>
        <div class="page-desc">设备、借用、知识库与问答的运行概览</div>
    </div>
    <div class="right">
        <a class="btn" href="${ctx}/admin/borrow">审批中心</a>
        <a class="btn" href="${ctx}/admin/equip">设备管理</a>
    </div>
</div>

<div class="stats">
    <div class="stat accent">
        <div class="label">设备总数</div>
        <div class="value">${ov.equipmentTotal}</div>
        <div class="hint">共 ${ov.qtyTotal} 台件</div>
        <span class="ico">📦</span>
    </div>
    <div class="stat ok">
        <div class="label">可借 / 在借</div>
        <div class="value">${ov.qtyAvailable} <span class="muted" style="font-size:15px">/ ${ov.qtyBorrowed}</span></div>
        <div class="hint">库存利用率 ${lab:pct(ov.qtyBorrowed, ov.qtyTotal)}%</div>
        <span class="ico">📊</span>
    </div>
    <div class="stat warn">
        <div class="label">待审批</div>
        <div class="value">${ov.pending}</div>
        <div class="hint">借用单 ${ov.borrowActive} 笔在借</div>
        <span class="ico">🕒</span>
    </div>
    <div class="stat danger">
        <div class="label">逾期未还</div>
        <div class="value">${ov.overdue}</div>
        <div class="hint">累计罚金 ${lab:money(ov.fineTotal)} 元</div>
        <span class="ico">⚠️</span>
    </div>
    <div class="stat">
        <div class="label">知识库文档</div>
        <div class="value">${ov.articleTotal}</div>
        <div class="hint">累计阅读 ${ov.viewsTotal} 次</div>
        <span class="ico">📚</span>
    </div>
    <div class="stat">
        <div class="label">问答次数</div>
        <div class="value">${ov.qaTotal}</div>
        <div class="hint">命中率 ${quality.hitRate}%</div>
        <span class="ico">💬</span>
    </div>
</div>

<div class="row mt16">
    <div class="col">
        <div class="card">
            <div class="card-head">
                <div class="card-title">近 6 个月借用趋势</div>
                <div class="right card-sub">按申请时间统计</div>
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

        <div class="card">
            <div class="card-head"><div class="card-title">设备分类分布</div></div>
            <lab:forEach items="${categoryDist}" var="c">
                <div style="margin-bottom:14px">
                    <div class="flex-between" style="margin-bottom:5px">
                        <span class="small">${lab:esc(c.name)}</span>
                        <span class="small muted num">${c.qty} 台</span>
                    </div>
                    <div class="bar alt"><i style="width:${lab:pct(c.qty, lab:max(categoryDist, 'qty'))}%"></i></div>
                </div>
            </lab:forEach>
        </div>

        <div class="card">
            <div class="card-head"><div class="card-title">借用状态分布</div></div>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr><th>状态</th><th class="num">数量</th><th style="width:45%">占比</th></tr>
                    </thead>
                    <tbody>
                    <lab:forEach items="${statusDist}" var="s">
                        <tr>
                            <td><span class="badge ${lab:cls(s.status)}">${s.label}</span></td>
                            <td class="num">${s.value}</td>
                            <td>
                                <div class="bar"><i style="width:${lab:pct(s.value, lab:max(statusDist, 'value'))}%"></i></div>
                            </td>
                        </tr>
                    </lab:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div class="col" style="max-width:420px;flex:0 0 420px">
        <div class="card">
            <div class="card-head"><div class="card-title">热门设备</div></div>
            <lab:if test="${empty topEquipment}">
                <div class="muted small">暂无借用记录</div>
            </lab:if>
            <ul class="list-clean">
                <lab:forEach items="${topEquipment}" var="e" varStatus="st">
                    <li>
                        <span class="dot" style="background:${st.index == 0 ? '#4f46e5' : '#c7d2fe'}"></span>
                        <div style="flex:1">
                            <div class="strong">${lab:esc(e.name)}</div>
                            <div class="muted small">借用 ${e.times} 次 · 共 ${e.qty} 台件</div>
                        </div>
                        <span class="badge">#${st.count}</span>
                    </li>
                </lab:forEach>
            </ul>
        </div>

        <div class="card">
            <div class="card-head"><div class="card-title">运行环境</div></div>
            <dl class="kv" style="grid-template-columns:92px 1fr">
                <dt>应用版本</dt>
                <dd>v${applicationScope.appVersion}</dd>
                <dt>启动时间</dt>
                <dd class="small">${applicationScope.startedAt}</dd>
                <dt>数据库</dt>
                <dd class="small" style="word-break:break-all">${lab:cut(dbInfo, 60)}</dd>
                <dt>连接池</dt>
                <dd>空闲 ${dbPool} · 累计创建 ${dbOpened}</dd>
                <dt>问答模式</dt>
                <dd>${llmEnabled ? '大模型 RAG' : '本地检索（未配置大模型）'}</dd>
                <dt>逾期巡检</dt>
                <dd>每 5 分钟扫描一次</dd>
            </dl>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "设备借用"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">设备借用</div>
        <div class="page-desc">共 ${page.total} 台设备，可借数量实时更新；单次借用最长 14 天，逾期每天 1 元/台</div>
    </div>
    <div class="right">
        <a class="btn" href="${ctx}/borrow/my">我的借用</a>
        <a class="btn" href="${ctx}/qa">借用规则问答</a>
    </div>
</div>

<div class="card">
    <div class="toolbar">
        <form class="flex grow" method="get" action="${ctx}/equip">
            <div class="search" style="flex:1">
                <input class="input" type="search" name="kw" value="${lab:esc(kw)}"
                       placeholder="搜索设备名称、编号或品牌">
            </div>
            <lab:if test="${categoryId > 0}">
                <input type="hidden" name="category" value="${categoryId}">
            </lab:if>
            <button class="btn btn-primary" type="submit">搜索</button>
            <lab:if test="${not empty kw or categoryId > 0}">
                <a class="btn btn-ghost" href="${ctx}/equip">清除</a>
            </lab:if>
        </form>
    </div>

    <div class="chips">
        <a class="chip ${categoryId == 0 ? 'active' : ''}" href="${ctx}/equip?kw=${lab:esc(kw)}">全部</a>
        <lab:forEach items="${categories}" var="c">
            <a class="chip ${categoryId == c.id ? 'active' : ''}"
               href="${ctx}/equip?category=${c.id}&kw=${lab:esc(kw)}">
                ${lab:esc(c.name)}<span class="n">${c.equipment_count}</span>
            </a>
        </lab:forEach>
    </div>
</div>

<lab:if test="${empty page.rows}">
    <div class="card mt16">
        <div class="empty"><div class="big">🔍</div>没有找到匹配的设备，换个关键词试试</div>
    </div>
</lab:if>

<lab:if test="${not empty page.rows}">
    <div class="eq-grid mt16">
        <lab:forEach items="${page.rows}" var="e">
            <div class="eq-card">
                <div class="eq-top">
                    <div class="eq-ico">📦</div>
                    <div style="flex:1;min-width:0">
                        <div class="eq-name">
                            <a href="${ctx}/equip/detail?id=${e.id}">${lab:esc(e.name)}</a>
                        </div>
                        <div class="eq-code">${lab:esc(e.code)}</div>
                    </div>
                    <span class="badge ${lab:cls(e.status)}">${lab:estatus(e.status)}</span>
                </div>
                <div class="eq-meta">
                    <span>${lab:esc(e.category_name)}</span>
                    <span>${lab:esc(e.brand)} ${lab:esc(e.model)}</span>
                </div>
                <div class="eq-meta">
                    <span>📍 ${lab:esc(e.location)}</span>
                </div>
                <div class="eq-foot">
                    <div class="eq-qty">可借 <b>${e.available_qty}</b> / ${e.total_qty} ${lab:esc(e.unit)}</div>
                    <div style="margin-left:auto">
                        <a class="btn btn-sm btn-primary" href="${ctx}/equip/detail?id=${e.id}">申请借用</a>
                    </div>
                </div>
            </div>
        </lab:forEach>
    </div>
</lab:if>

<lab:pager page="${page}"/>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

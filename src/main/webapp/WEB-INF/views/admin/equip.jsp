<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "设备管理"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">设备管理</div>
        <div class="page-desc">共 ${page.total} 台设备 · 修改库存总量会自动重算可借数量</div>
    </div>
    <div class="right">
        <a class="btn" href="${ctx}/admin/equip/category">分类管理</a>
        <a class="btn btn-primary" href="${ctx}/admin/equip/edit">新增设备</a>
    </div>
</div>

<div class="card">
    <div class="toolbar">
        <form class="flex grow" method="get" action="${ctx}/admin/equip">
            <div class="search" style="flex:1">
                <input class="input" type="search" name="kw" value="${lab:esc(kw)}"
                       placeholder="搜索设备名称、编号或品牌">
            </div>
            <select class="select" name="category" style="width:160px">
                <option value="0">全部分类</option>
                <lab:forEach items="${categories}" var="c">
                    <option value="${c.id}" ${categoryId == c.id ? 'selected' : ''}>${lab:esc(c.name)}</option>
                </lab:forEach>
            </select>
            <select class="select" name="status" style="width:140px">
                <option value="">全部状态</option>
                <option value="AVAILABLE" ${status == 'AVAILABLE' ? 'selected' : ''}>可借</option>
                <option value="MAINTENANCE" ${status == 'MAINTENANCE' ? 'selected' : ''}>维修中</option>
                <option value="SCRAPPED" ${status == 'SCRAPPED' ? 'selected' : ''}>已报废</option>
            </select>
            <button class="btn btn-primary" type="submit">筛选</button>
            <a class="btn btn-ghost" href="${ctx}/admin/equip">重置</a>
        </form>
    </div>
</div>

<div class="card">
    <lab:if test="${empty page.rows}">
        <div class="empty"><div class="big">📦</div>还没有设备，先新增一台吧</div>
    </lab:if>

    <lab:if test="${not empty page.rows}">
        <div class="table-wrap">
            <table class="table">
                <thead>
                <tr>
                    <th>编号</th>
                    <th>设备</th>
                    <th>分类</th>
                    <th>存放地点</th>
                    <th class="num">库存 / 可借</th>
                    <th>状态</th>
                    <th class="right">操作</th>
                </tr>
                </thead>
                <tbody>
                <lab:forEach items="${page.rows}" var="e">
                    <tr>
                        <td class="mono muted">${lab:esc(e.code)}</td>
                        <td>
                            <div class="strong">${lab:esc(e.name)}</div>
                            <div class="muted small">${lab:esc(e.brand)} ${lab:esc(e.model)}</div>
                        </td>
                        <td>${lab:esc(e.category_name)}</td>
                        <td class="muted">${lab:esc(e.location)}</td>
                        <td class="num">
                            <b>${e.available_qty}</b> / ${e.total_qty} ${lab:esc(e.unit)}
                            <div class="bar" style="margin-top:6px;width:90px">
                                <i style="width:${lab:pct(e.available_qty, e.total_qty)}%"></i>
                            </div>
                        </td>
                        <td><span class="badge ${lab:cls(e.status)}">${lab:estatus(e.status)}</span></td>
                        <td class="right nowrap">
                            <a class="btn btn-sm" href="${ctx}/admin/equip/edit?id=${e.id}">编辑</a>
                            <form method="post" action="${ctx}/admin/equip/delete" style="display:inline">
                                <input type="hidden" name="id" value="${e.id}">
                                <button class="btn btn-sm btn-danger" type="submit"
                                        data-confirm="删除后不可恢复，确认删除《${lab:esc(e.name)}》？">删除</button>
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

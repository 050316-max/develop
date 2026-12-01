<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", empty device ? "新增设备" : "编辑设备"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">${empty device ? '新增设备' : '编辑设备'}</div>
        <div class="page-desc">编号唯一；库存总量变更时会按在借数量重算可借数</div>
    </div>
    <div class="right">
        <a class="btn" href="${ctx}/admin/equip">返回列表</a>
    </div>
</div>

<div class="card">
    <form method="post" action="${ctx}/admin/equip/save">
        <lab:if test="${not empty device}">
            <input type="hidden" name="id" value="${device.id}">
        </lab:if>

        <div class="form-grid">
            <div class="field">
                <label for="code">设备编号 *</label>
                <input class="input" id="code" name="code" value="${lab:esc(device.code)}"
                       placeholder="如 EQ-1001" required>
            </div>
            <div class="field">
                <label for="name">设备名称 *</label>
                <input class="input" id="name" name="name" value="${lab:esc(device.name)}" required>
            </div>
            <div class="field">
                <label for="categoryId">分类</label>
                <select class="select" id="categoryId" name="categoryId">
                    <lab:forEach items="${categories}" var="c">
                        <option value="${c.id}" ${device.category_id == c.id ? 'selected' : ''}>${lab:esc(c.name)}</option>
                    </lab:forEach>
                </select>
            </div>
            <div class="field">
                <label for="status">状态</label>
                <select class="select" id="status" name="status">
                    <option value="AVAILABLE" ${device.status == 'AVAILABLE' ? 'selected' : ''}>可借</option>
                    <option value="MAINTENANCE" ${device.status == 'MAINTENANCE' ? 'selected' : ''}>维修中</option>
                    <option value="SCRAPPED" ${device.status == 'SCRAPPED' ? 'selected' : ''}>已报废</option>
                </select>
            </div>
            <div class="field">
                <label for="brand">品牌</label>
                <input class="input" id="brand" name="brand" value="${lab:esc(device.brand)}">
            </div>
            <div class="field">
                <label for="model">型号</label>
                <input class="input" id="model" name="model" value="${lab:esc(device.model)}">
            </div>
            <div class="field">
                <label for="location">存放地点</label>
                <input class="input" id="location" name="location" value="${lab:esc(device.location)}"
                       placeholder="如 电子实验室 A-301">
            </div>
            <div class="field">
                <label for="totalQty">库存总量 *</label>
                <input class="input" id="totalQty" name="totalQty" type="number" min="1"
                       value="${empty device ? 1 : device.total_qty}" required>
                <div class="hint">
                    <lab:if test="${not empty device}">当前在借 ${device.total_qty - device.available_qty} ${lab:esc(device.unit)}</lab:if>
                </div>
            </div>
            <div class="field">
                <label for="unit">计量单位</label>
                <input class="input" id="unit" name="unit" value="${empty device ? '台' : lab:esc(device.unit)}">
            </div>
            <div class="field full">
                <label for="description">设备说明</label>
                <textarea class="textarea" id="description" name="description" rows="4"
                          placeholder="配件、使用注意事项等">${lab:esc(device.description)}</textarea>
            </div>
        </div>

        <div class="flex mt16">
            <button class="btn btn-primary" type="submit">保存</button>
            <a class="btn" href="${ctx}/admin/equip">取消</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

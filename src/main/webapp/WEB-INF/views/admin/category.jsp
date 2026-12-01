<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "设备分类"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">设备分类</div>
        <div class="page-desc">分类下还有设备时不允许删除</div>
    </div>
    <div class="right">
        <a class="btn" href="${ctx}/admin/equip">返回设备列表</a>
    </div>
</div>

<div class="row">
    <div class="col">
        <div class="card">
            <div class="card-head"><div class="card-title">分类列表</div></div>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>名称</th>
                        <th>编码</th>
                        <th class="num">排序</th>
                        <th class="num">设备数</th>
                        <th class="right">操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <lab:forEach items="${categories}" var="c">
                        <tr>
                            <td class="strong">${lab:esc(c.name)}</td>
                            <td class="mono muted">${lab:esc(c.code)}</td>
                            <td class="num">${c.sort_no}</td>
                            <td class="num">${c.equipment_count}</td>
                            <td class="right">
                                <form method="post" action="${ctx}/admin/equip/category/delete" style="display:inline">
                                    <input type="hidden" name="id" value="${c.id}">
                                    <button class="btn btn-sm btn-danger" type="submit"
                                            data-confirm="确认删除分类《${lab:esc(c.name)}》？">删除</button>
                                </form>
                            </td>
                        </tr>
                    </lab:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div class="col" style="max-width:360px;flex:0 0 360px">
        <div class="card">
            <div class="card-head"><div class="card-title">新增分类</div></div>
            <form method="post" action="${ctx}/admin/equip/category/save">
                <div class="field">
                    <label for="name">分类名称 *</label>
                    <input class="input" id="name" name="name" required>
                </div>
                <div class="field">
                    <label for="code">分类编码</label>
                    <input class="input" id="code" name="code" placeholder="如 ELEC">
                </div>
                <div class="field">
                    <label for="sortNo">排序（小的在前）</label>
                    <input class="input" id="sortNo" name="sortNo" type="number" value="10">
                </div>
                <button class="btn btn-primary btn-block" type="submit">保存</button>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "设备详情"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">${lab:esc(device.name)}</div>
        <div class="page-desc">
            ${lab:esc(device.code)} · ${lab:esc(device.category_name)}
            · <span class="badge ${lab:cls(device.status)}">${lab:estatus(device.status)}</span>
        </div>
    </div>
    <div class="right">
        <a class="btn" href="${ctx}/equip">返回列表</a>
    </div>
</div>

<div class="row">
    <div class="col">
        <div class="card">
            <div class="card-head">
                <div class="card-title">设备信息</div>
                <div class="right">可借 <b class="strong">${device.available_qty}</b> / ${device.total_qty} ${lab:esc(device.unit)}</div>
            </div>
            <dl class="kv">
                <dt>设备编号</dt>
                <dd class="mono">${lab:esc(device.code)}</dd>
                <dt>分类</dt>
                <dd>${lab:esc(device.category_name)}</dd>
                <dt>品牌型号</dt>
                <dd>${lab:esc(device.brand)} ${lab:esc(device.model)}</dd>
                <dt>存放地点</dt>
                <dd>${lab:esc(device.location)}</dd>
                <dt>状态</dt>
                <dd><span class="badge ${lab:cls(device.status)}">${lab:estatus(device.status)}</span></dd>
                <dt>在借数量</dt>
                <dd>${device.total_qty - device.available_qty} ${lab:esc(device.unit)}</dd>
            </dl>
            <div class="divider"></div>
            <div class="card-title" style="margin-bottom:8px">设备说明</div>
            <div class="muted" style="white-space:pre-wrap">${lab:esc(device.description)}</div>
        </div>

        <lab:if test="${not empty related}">
            <div class="card">
                <div class="card-head"><div class="card-title">同类设备</div></div>
                <div class="table-wrap">
                    <table class="table">
                        <thead>
                        <tr><th>名称</th><th>编号</th><th>状态</th><th class="right">可借</th></tr>
                        </thead>
                        <tbody>
                        <lab:forEach items="${related}" var="r">
                            <tr>
                                <td><a href="${ctx}/equip/detail?id=${r.id}">${lab:esc(r.name)}</a></td>
                                <td class="mono muted">${lab:esc(r.code)}</td>
                                <td><span class="badge ${lab:cls(r.status)}">${lab:estatus(r.status)}</span></td>
                                <td class="right num">${r.available_qty}</td>
                            </tr>
                        </lab:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </lab:if>
    </div>

    <div class="col" style="max-width:420px;flex:0 0 420px">
        <div class="card">
            <div class="card-head"><div class="card-title">申请借用</div></div>

            <lab:if test="${device.status != 'AVAILABLE'}">
                <div class="alert alert-info">该设备当前为「${lab:estatus(device.status)}」，暂不可借。</div>
            </lab:if>
            <lab:if test="${device.status == 'AVAILABLE' and device.available_qty <= 0}">
                <div class="alert alert-error">可借数量为 0，请等待其他同学归还。</div>
            </lab:if>

            <lab:if test="${device.status == 'AVAILABLE' and device.available_qty > 0}">
                <form method="post" action="${ctx}/equip/apply">
                    <input type="hidden" name="equipmentId" value="${device.id}">
                    <div class="field">
                        <label for="quantity">借用数量（当前可借 ${device.available_qty} ${lab:esc(device.unit)}）</label>
                        <input class="input" id="quantity" name="quantity" type="number"
                               min="1" max="${device.available_qty}" value="1" required>
                    </div>
                    <div class="field">
                        <label for="startTime">开始时间</label>
                        <input class="input" id="startTime" name="startTime" type="datetime-local" required>
                    </div>
                    <div class="field">
                        <label for="dueTime">预计归还时间</label>
                        <input class="input" id="dueTime" name="dueTime" type="datetime-local" required>
                        <div class="hint">单次借用最长 14 天，逾期按 1 元/天/台计罚金</div>
                    </div>
                    <div class="field">
                        <label for="purpose">借用用途</label>
                        <textarea class="textarea" id="purpose" name="purpose" rows="3"
                                  placeholder="如：模电课程实验、毕业设计模型打印" required></textarea>
                    </div>
                    <div class="muted small" style="margin-bottom:12px">
                        你当前有 <b>${myActive}</b> 笔进行中的借用（上限 3 笔）。
                    </div>
                    <button class="btn btn-primary btn-block" type="submit">提交申请</button>
                </form>
            </lab:if>

            <div class="divider"></div>
            <div class="muted small" style="line-height:1.9">
                · 提交后由管理员或教师审批，一般 1 个工作日内处理。<br>
                · 审批通过后请在开始时间后到 ${lab:esc(device.location)} 领取。<br>
                · 归还时系统自动结算逾期罚金。
            </div>
        </div>
    </div>
</div>

<script>
    (function () {
        function pad(n) { return n < 10 ? '0' + n : '' + n; }
        function iso(d) {
            return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate())
                + 'T' + pad(d.getHours()) + ':' + pad(d.getMinutes());
        }
        var now = new Date();
        now.setMinutes(0, 0, 0);
        var s = document.getElementById('startTime');
        var e = document.getElementById('dueTime');
        if (s && !s.value) s.value = iso(now);
        if (s) s.min = iso(now);
        if (e && !e.value) e.value = iso(new Date(now.getTime() + 7 * 86400000));
        if (e) e.min = iso(now);
    })();
</script>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

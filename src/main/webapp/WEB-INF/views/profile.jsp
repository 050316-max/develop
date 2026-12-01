<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "个人中心"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">个人中心</div>
        <div class="page-desc">${lab:role(me.role)} · 账号 ${lab:esc(me.username)}</div>
    </div>
</div>

<div class="row">
    <div class="col">
        <div class="card">
            <div class="card-head"><div class="card-title">基本资料</div></div>
            <form method="post" action="${ctx}/profile">
                <input type="hidden" name="action" value="profile">
                <div class="form-grid">
                    <div class="field">
                        <label for="realName">真实姓名 *</label>
                        <input class="input" id="realName" name="realName" value="${lab:esc(me.real_name)}" required>
                    </div>
                    <div class="field">
                        <label>学号 / 工号</label>
                        <input class="input" value="${lab:esc(me.student_no)}" disabled>
                    </div>
                    <div class="field">
                        <label for="phone">手机号</label>
                        <input class="input" id="phone" name="phone" value="${lab:esc(me.phone)}">
                    </div>
                    <div class="field">
                        <label for="email">邮箱</label>
                        <input class="input" id="email" name="email" type="email" value="${lab:esc(me.email)}">
                    </div>
                </div>
                <button class="btn btn-primary" type="submit">保存资料</button>
            </form>
        </div>

        <div class="card">
            <div class="card-head"><div class="card-title">修改密码</div></div>
            <form method="post" action="${ctx}/profile">
                <input type="hidden" name="action" value="password">
                <div class="form-grid">
                    <div class="field">
                        <label for="oldPassword">原密码</label>
                        <input class="input" id="oldPassword" name="oldPassword" type="password" required>
                    </div>
                    <div class="field"></div>
                    <div class="field">
                        <label for="newPassword">新密码</label>
                        <input class="input" id="newPassword" name="newPassword" type="password"
                               placeholder="至少 6 位" required>
                    </div>
                    <div class="field">
                        <label for="confirm">确认新密码</label>
                        <input class="input" id="confirm" name="confirm" type="password" required>
                    </div>
                </div>
                <button class="btn" type="submit">修改密码</button>
                <span class="muted small" style="margin-left:8px">修改成功后需要重新登录</span>
            </form>
        </div>
    </div>

    <div class="col" style="max-width:340px;flex:0 0 340px">
        <div class="card">
            <div class="card-head"><div class="card-title">账号信息</div></div>
            <div class="flex" style="gap:14px;margin-bottom:16px">
                <span class="avatar" style="width:52px;height:52px;font-size:20px">${lab:avatar(me.real_name)}</span>
                <div>
                    <div class="strong" style="font-size:16px">${lab:esc(me.real_name)}</div>
                    <div class="muted small">${lab:role(me.role)} · ${lab:esc(me.username)}</div>
                </div>
            </div>
            <dl class="kv" style="grid-template-columns:80px 1fr">
                <dt>注册时间</dt>
                <dd class="small">${lab:dt(me.created_at)}</dd>
                <dt>账号状态</dt>
                <dd>
                    <lab:if test="${me.status == 1}"><span class="badge available">正常</span></lab:if>
                    <lab:if test="${me.status != 1}"><span class="badge cancelled">已停用</span></lab:if>
                </dd>
                <dt>权限</dt>
                <dd class="small">
                    <lab:if test="${me.role == 'ADMIN'}">设备 / 用户 / 知识库 / 审批 / 统计 全部权限</lab:if>
                    <lab:if test="${me.role == 'TEACHER'}">审批、设备与知识库维护、统计</lab:if>
                    <lab:if test="${me.role == 'STUDENT'}">浏览设备、申请借用、归还、知识库与问答</lab:if>
                </dd>
            </dl>
            <div class="divider"></div>
            <a class="btn btn-block" href="${ctx}/notify">查看消息通知</a>
        </div>

        <div class="card">
            <div class="card-head"><div class="card-title">常用入口</div></div>
            <div class="grid" style="gap:8px">
                <a class="btn" href="${ctx}/borrow/my">我的借用</a>
                <a class="btn" href="${ctx}/equip">设备借用</a>
                <a class="btn" href="${ctx}/qa">智能问答</a>
                <lab:if test="${me.role == 'ADMIN' or me.role == 'TEACHER'}">
                    <a class="btn" href="${ctx}/admin/borrow">审批中心</a>
                    <a class="btn" href="${ctx}/admin/stats">数据统计</a>
                </lab:if>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

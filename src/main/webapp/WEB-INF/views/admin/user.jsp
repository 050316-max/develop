<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "用户管理"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">用户管理</div>
        <div class="page-desc">共 ${page.total} 个账号 · 管理员与教师 ${staffCount} 人</div>
    </div>
</div>

<div class="card">
    <div class="toolbar">
        <form class="flex grow" method="get" action="${ctx}/admin/user">
            <div class="search" style="flex:1">
                <input class="input" type="search" name="kw" value="${lab:esc(kw)}"
                       placeholder="搜索用户名、姓名或学号">
            </div>
            <select class="select" name="role" style="width:130px">
                <option value="">全部角色</option>
                <option value="ADMIN" ${role == 'ADMIN' ? 'selected' : ''}>管理员</option>
                <option value="TEACHER" ${role == 'TEACHER' ? 'selected' : ''}>教师</option>
                <option value="STUDENT" ${role == 'STUDENT' ? 'selected' : ''}>学生</option>
            </select>
            <button class="btn btn-primary" type="submit">筛选</button>
            <a class="btn btn-ghost" href="${ctx}/admin/user">重置</a>
        </form>
    </div>

    <div class="table-wrap">
        <table class="table">
            <thead>
            <tr>
                <th>账号</th>
                <th>姓名 / 学号</th>
                <th>联系方式</th>
                <th>角色</th>
                <th>状态</th>
                <th class="right">操作</th>
            </tr>
            </thead>
            <tbody>
            <lab:forEach items="${page.rows}" var="u">
                <tr>
                    <td>
                        <div class="flex">
                            <span class="avatar" style="width:28px;height:28px;font-size:12px">${lab:avatar(u.real_name)}</span>
                            <span class="mono">${lab:esc(u.username)}</span>
                        </div>
                    </td>
                    <td>
                        <div class="strong">${lab:esc(u.real_name)}</div>
                        <div class="muted small">${lab:esc(u.student_no)}</div>
                    </td>
                    <td class="muted small">
                        <div>${lab:esc(u.phone)}</div>
                        <div>${lab:esc(u.email)}</div>
                    </td>
                    <td><span class="badge badge-approved">${lab:role(u.role)}</span></td>
                    <td>
                        <lab:if test="${u.status == 1}"><span class="badge available">正常</span></lab:if>
                        <lab:if test="${u.status != 1}"><span class="badge cancelled">已停用</span></lab:if>
                    </td>
                    <td class="right nowrap">
                        <button class="btn btn-sm" type="button"
                                onclick="resetPwd(${u.id}, '${lab:esc(u.username)}')">重置密码</button>
                        <form method="post" action="${ctx}/admin/user/toggle" style="display:inline">
                            <input type="hidden" name="id" value="${u.id}">
                            <button class="btn btn-sm ${u.status == 1 ? 'btn-danger' : ''}" type="submit"
                                    data-confirm="确认切换该账号的启用状态？">
                                ${u.status == 1 ? '停用' : '启用'}
                            </button>
                        </form>
                    </td>
                </tr>
            </lab:forEach>
            </tbody>
        </table>
    </div>

    <lab:pager page="${page}"/>
</div>

<div class="card">
    <details>
        <summary class="strong" style="cursor:pointer">+ 新增用户（教师 / 管理员 / 学生）</summary>
        <form method="post" action="${ctx}/admin/user/save" class="mt16">
            <div class="form-grid">
                <div class="field">
                    <label for="username">用户名 *</label>
                    <input class="input" id="username" name="username" placeholder="3~20 位字母数字下划线" required>
                </div>
                <div class="field">
                    <label for="realName">真实姓名 *</label>
                    <input class="input" id="realName" name="realName" required>
                </div>
                <div class="field">
                    <label for="studentNo">学号 / 工号</label>
                    <input class="input" id="studentNo" name="studentNo">
                </div>
                <div class="field">
                    <label for="role">角色</label>
                    <select class="select" id="role" name="role">
                        <option value="STUDENT">学生</option>
                        <option value="TEACHER">教师</option>
                        <option value="ADMIN">管理员</option>
                    </select>
                </div>
                <div class="field">
                    <label for="phone">手机号</label>
                    <input class="input" id="phone" name="phone">
                </div>
                <div class="field">
                    <label for="email">邮箱</label>
                    <input class="input" id="email" name="email" type="email">
                </div>
                <div class="field">
                    <label for="password">初始密码</label>
                    <input class="input" id="password" name="password" value="123456">
                    <div class="hint">默认 123456，首次登录后请提醒对方修改</div>
                </div>
            </div>
            <button class="btn btn-primary" type="submit">创建账号</button>
        </form>
    </details>
</div>

<form id="resetForm" method="post" action="${ctx}/admin/user/reset" style="display:none">
    <input type="hidden" name="id" id="resetId">
    <input type="hidden" name="newPassword" id="resetPwd">
</form>

<script>
    function resetPwd(id, username) {
        var pwd = window.prompt('为账号 ' + username + ' 设置新密码（至少 6 位）：', '123456');
        if (!pwd) return;
        document.getElementById('resetId').value = id;
        document.getElementById('resetPwd').value = pwd;
        document.getElementById('resetForm').submit();
    }
</script>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

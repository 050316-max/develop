<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", empty a ? "写新文章" : "编辑文章"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">${empty a ? '写新文章' : '编辑文章'}</div>
        <div class="page-desc">正文按空行分段；保存为已发布后，智能问答立即能检索到</div>
    </div>
    <div class="right">
        <a class="btn" href="${ctx}/admin/kb">返回列表</a>
    </div>
</div>

<div class="card">
    <form method="post" action="${ctx}/admin/kb/save">
        <lab:if test="${not empty a}">
            <input type="hidden" name="id" value="${a.id}">
        </lab:if>

        <div class="form-grid">
            <div class="field full">
                <label for="title">标题 *</label>
                <input class="input" id="title" name="title" value="${lab:esc(a.title)}"
                       placeholder="如 实验设备借用流程说明" required>
            </div>
            <div class="field">
                <label for="category">分类</label>
                <input class="input" id="category" name="category" list="catList"
                       value="${lab:esc(a.category)}" placeholder="规章制度 / 操作指南 / 常见问题 / 安全须知">
                <datalist id="catList">
                    <lab:forEach items="${categories}" var="c">
                        <option value="${lab:esc(c.name)}"></option>
                    </lab:forEach>
                </datalist>
            </div>
            <div class="field">
                <label for="status">状态</label>
                <select class="select" id="status" name="status">
                    <option value="PUBLISHED" ${a.status == 'PUBLISHED' or empty a ? 'selected' : ''}>已发布</option>
                    <option value="DRAFT" ${a.status == 'DRAFT' ? 'selected' : ''}>草稿</option>
                    <option value="ARCHIVED" ${a.status == 'ARCHIVED' ? 'selected' : ''}>已归档</option>
                </select>
            </div>
            <div class="field full">
                <label for="tags">标签</label>
                <input class="input" id="tags" name="tags" value="${lab:esc(a.tags)}"
                       placeholder="多个标签用逗号分隔，如 借用,流程,审批">
                <div class="hint">标签参与检索加权，建议填写 3~5 个关键词</div>
            </div>
            <div class="field full">
                <label for="summary">摘要</label>
                <input class="input" id="summary" name="summary" value="${lab:esc(a.summary)}"
                       placeholder="留空则自动截取正文前 120 字">
            </div>
            <div class="field full">
                <label for="content">正文 *</label>
                <textarea class="textarea" id="content" name="content" rows="16"
                          placeholder="分条说明效果最好，例如：&#10;一、适用范围&#10;……&#10;&#10;二、办理流程&#10;……"
                          required>${lab:esc(a.content)}</textarea>
                <div class="hint">空行分段；条目用「一、」「1.」开头，问答抽取时更容易命中关键句</div>
            </div>
        </div>

        <div class="flex mt16">
            <button class="btn btn-primary" type="submit">保存文章</button>
            <a class="btn" href="${ctx}/admin/kb">取消</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

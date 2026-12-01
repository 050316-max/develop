<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "文章详情"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="row">
    <div class="col">
        <div class="card">
            <div class="article-title">${lab:esc(a.title)}</div>
            <div class="kb-meta" style="margin-bottom:18px">
                <span class="tag">${lab:esc(a.category)}</span>
                <span>${lab:esc(a.author_name)}</span>
                <span>${lab:dt(a.updated_at)}</span>
                <span>${a.views} 次阅读</span>
            </div>
            <div class="article">${lab:para(a.content)}</div>

            <lab:if test="${not empty a.tags}">
                <div class="divider"></div>
                <div>
                    <lab:forEach items="${lab:split(a.tags)}" var="t">
                        <a class="tag" href="${ctx}/kb?kw=${lab:esc(t)}">${lab:esc(t)}</a>
                    </lab:forEach>
                </div>
            </lab:if>
        </div>

        <lab:if test="${not empty related}">
            <div class="card">
                <div class="card-head"><div class="card-title">相关文档</div></div>
                <div class="kb-list">
                    <lab:forEach items="${related}" var="r">
                        <a class="kb-item" href="${ctx}/kb/detail?id=${r.id}">
                            <h3>${lab:esc(r.title)}</h3>
                            <p>${lab:esc(r.summary)}</p>
                        </a>
                    </lab:forEach>
                </div>
            </div>
        </lab:if>
    </div>

    <div class="col" style="max-width:300px;flex:0 0 300px">
        <div class="card">
            <div class="card-head"><div class="card-title">就这篇提问</div></div>
            <form method="get" action="${ctx}/qa">
                <div class="field">
                    <label for="q">想问什么？</label>
                    <input class="input" id="q" name="q" value="${lab:esc(a.title)}">
                </div>
                <button class="btn btn-primary btn-block" type="submit">问助手</button>
            </form>
        </div>
        <div class="card">
            <div class="card-head"><div class="card-title">热门文档</div></div>
            <ul class="list-clean">
                <lab:forEach items="${hot}" var="h">
                    <li>
                        <span class="dot"></span>
                        <div style="flex:1">
                            <a href="${ctx}/kb/detail?id=${h.id}">${lab:esc(h.title)}</a>
                            <div class="muted small">${h.views} 次阅读</div>
                        </div>
                    </li>
                </lab:forEach>
            </ul>
        </div>
        <div class="card">
            <a class="btn btn-block" href="${ctx}/kb">← 返回知识库</a>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

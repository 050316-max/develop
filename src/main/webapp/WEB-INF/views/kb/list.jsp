<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "知识库"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">知识库</div>
        <div class="page-desc">共 ${page.total} 篇文档 · 规章制度、操作指南与常见问题</div>
    </div>
    <div class="right">
        <a class="btn btn-primary" href="${ctx}/qa">直接问助手</a>
    </div>
</div>

<div class="card">
    <form class="toolbar" method="get" action="${ctx}/kb">
        <div class="search grow">
            <input class="input" type="search" name="kw" value="${lab:esc(kw)}"
                   placeholder="搜索标题、摘要或标签，如 逾期">
        </div>
        <lab:if test="${not empty category}">
            <input type="hidden" name="category" value="${lab:esc(category)}">
        </lab:if>
        <button class="btn btn-primary" type="submit">搜索</button>
        <lab:if test="${not empty kw or not empty category}">
            <a class="btn btn-ghost" href="${ctx}/kb">清除</a>
        </lab:if>
    </form>

    <div class="chips">
        <a class="chip ${empty category ? 'active' : ''}" href="${ctx}/kb?kw=${lab:esc(kw)}">全部</a>
        <lab:forEach items="${categories}" var="c">
            <a class="chip ${category == c.name ? 'active' : ''}" href="${ctx}/kb?category=${c.name}&kw=${lab:esc(kw)}">
                ${lab:esc(c.name)}<span class="n">${c.article_count}</span>
            </a>
        </lab:forEach>
    </div>
</div>

<div class="row mt16">
    <div class="col">
        <lab:if test="${empty page.rows}">
            <div class="card">
                <div class="empty"><div class="big">📚</div>没有找到相关文档，试试其他关键词</div>
            </div>
        </lab:if>

        <lab:if test="${not empty page.rows}">
            <div class="kb-list">
                <lab:forEach items="${page.rows}" var="a">
                    <a class="kb-item" href="${ctx}/kb/detail?id=${a.id}">
                        <h3>${lab:esc(a.title)}</h3>
                        <p>${lab:esc(a.summary)}</p>
                        <div class="kb-meta">
                            <span>${lab:esc(a.category)}</span>
                            <span>${lab:esc(a.author_name)}</span>
                            <span>${a.views} 次阅读</span>
                            <span>${lab:ago(a.updated_at)}更新</span>
                        </div>
                        <lab:if test="${not empty a.tags}">
                            <div class="mt8">
                                <lab:forEach items="${lab:split(a.tags)}" var="t">
                                    <span class="tag">${lab:esc(t)}</span>
                                </lab:forEach>
                            </div>
                        </lab:if>
                    </a>
                </lab:forEach>
            </div>
            <lab:pager page="${page}"/>
        </lab:if>
    </div>

    <div class="col" style="max-width:300px;flex:0 0 300px">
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
            <div class="card-head"><div class="card-title">找不到答案？</div></div>
            <p class="muted small mb0">
                直接用自然语言提问，助手会检索知识库并给出出处；
                没命中时会推荐相近的条目。
            </p>
            <a class="btn btn-primary btn-block mt16" href="${ctx}/qa">打开智能问答</a>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

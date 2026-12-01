<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="lab" uri="http://campus.lab/fn" %>
<% request.setAttribute("pageTitle", "智能问答"); %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>

<div class="page-head">
    <div>
        <div class="page-title">智能问答</div>
        <div class="page-desc">基于知识库检索作答，并给出原文出处；未配置大模型时使用抽取式答案</div>
    </div>
    <div class="right">
        <a class="btn" href="${ctx}/kb">浏览知识库</a>
    </div>
</div>

<div class="qa-layout">
    <div class="card chat-box">
        <div class="chat-log" id="chatLog">
            <div class="msg bot">你好，我是实验设备助手。
我可以回答借用流程、审批时限、归还与逾期罚金、赔偿标准、开放时间等问题。
答案来自知识库检索，会标注出处。</div>
        </div>

        <div class="suggest">
            <lab:forEach items="${suggestions}" var="s">
                <button type="button" data-q="${lab:esc(s)}">${lab:esc(s)}</button>
            </lab:forEach>
        </div>

        <form class="chat-input" id="qaForm">
            <textarea class="textarea" id="qaInput" rows="1"
                      placeholder="输入你的问题，Enter 发送，Shift + Enter 换行"></textarea>
            <button class="btn btn-primary" id="qaSend" type="submit">发送</button>
        </form>
    </div>

    <div>
        <div class="card">
            <div class="card-head"><div class="card-title">热门提问</div></div>
            <lab:if test="${empty hot}">
                <div class="muted small">还没有提问记录</div>
            </lab:if>
            <ul class="list-clean">
                <lab:forEach items="${hot}" var="h">
                    <li>
                        <span class="dot"></span>
                        <div style="flex:1">
                            <a href="#" data-q="${lab:esc(h.question)}">${lab:esc(h.question)}</a>
                            <div class="muted small">${h.times} 次提问</div>
                        </div>
                    </li>
                </lab:forEach>
            </ul>
        </div>

        <div class="card">
            <div class="card-head"><div class="card-title">我最近问过</div></div>
            <lab:if test="${empty recent}">
                <div class="muted small">暂无记录</div>
            </lab:if>
            <ul class="list-clean">
                <lab:forEach items="${recent}" var="r">
                    <li>
                        <span class="dot"></span>
                        <div style="flex:1">
                            <a href="#" data-q="${lab:esc(r.question)}">${lab:esc(r.question)}</a>
                            <div class="muted small">${lab:ago(r.created_at)} · ${r.source == 'LLM' ? '大模型' : '本地检索'}</div>
                        </div>
                    </li>
                </lab:forEach>
            </ul>
        </div>

        <div class="card">
            <div class="card-head"><div class="card-title">运行指标</div></div>
            <dl class="kv" style="grid-template-columns:88px 1fr">
                <dt>累计提问</dt>
                <dd>${quality.total} 次</dd>
                <dt>命中率</dt>
                <dd>${quality.hitRate}%（命中知识库 ${quality.matched} 次）</dd>
                <dt>回答方式</dt>
                <dd>${applicationScope.llmEnabled ? '大模型 RAG' : '本地检索抽取'}</dd>
            </dl>
        </div>
    </div>
</div>

<input type="hidden" id="qaPrefill" value="${lab:esc(prefill)}">
<script>
    document.addEventListener('DOMContentLoaded', function () {
        // 延后一点，等 app.js 绑定完 submit 事件
        setTimeout(function () {
            var p = document.getElementById('qaPrefill');
            var input = document.getElementById('qaInput');
            if (p && p.value && input) {
                input.value = p.value;
                document.getElementById('qaForm').dispatchEvent(new Event('submit', {cancelable: true}));
            }
        }, 60);
    });
</script>

<%@ include file="/WEB-INF/views/common/foot.jspf" %>

/* =============================================================================
   前端交互：提示自动消失、删除确认、智能问答、通知角标
   无框架依赖，直接操作 DOM。
   ============================================================================= */
(function () {
    'use strict';

    var CTX = window.APP_CTX || '';

    function esc(s) {
        return String(s == null ? '' : s)
            .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
    }

    document.addEventListener('DOMContentLoaded', function () {
        // 1. 操作提示 4 秒后淡出
        var flash = document.querySelector('.flash:not(.hide)');
        if (flash) {
            setTimeout(function () {
                flash.classList.add('fade');
                setTimeout(function () { flash.classList.add('hide'); }, 450);
            }, 4000);
        }

        // 2. 危险操作二次确认
        document.querySelectorAll('[data-confirm]').forEach(function (el) {
            el.addEventListener('click', function (e) {
                if (!window.confirm(el.getAttribute('data-confirm'))) {
                    e.preventDefault();
                    e.stopPropagation();
                }
            });
        });

        // 3. 侧边栏遮罩：点击内容区收起
        document.addEventListener('click', function (e) {
            if (!document.body.classList.contains('nav-open')) return;
            if (e.target.closest('.sidebar') || e.target.closest('.menu-btn')) return;
            document.body.classList.remove('nav-open');
        });

        initQa();
        initUnread();
    });

    // ---------------------------------------------------------------- 智能问答
    function initQa() {
        var form = document.getElementById('qaForm');
        if (!form) return;

        var input = document.getElementById('qaInput');
        var log = document.getElementById('chatLog');
        var submit = document.getElementById('qaSend');

        form.addEventListener('submit', function (e) {
            e.preventDefault();
            send();
        });

        input.addEventListener('keydown', function (e) {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                send();
            }
        });

        // 推荐问题 / 相关追问 都是 button[data-q]
        document.addEventListener('click', function (e) {
            var btn = e.target.closest('[data-q]');
            if (!btn) return;
            input.value = btn.getAttribute('data-q');
            send();
        });

        function send() {
            var q = (input.value || '').trim();
            if (!q) return;
            input.value = '';
            input.style.height = 'auto';
            addMsg('user', q);
            var box = addMsg('bot', '正在检索知识库…');
            submit.disabled = true;

            var body = 'question=' + encodeURIComponent(q);
            fetch(CTX + '/api/qa/ask', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                credentials: 'same-origin',
                body: body
            }).then(function (r) {
                return r.json();
            }).then(function (res) {
                if (!res || res.code !== 0) {
                    box.textContent = (res && res.msg) || '请求失败，请稍后重试。';
                    return;
                }
                render(box, res.data, q);
            }).catch(function () {
                box.textContent = '网络异常，问答服务暂时不可用。';
            }).finally(function () {
                submit.disabled = false;
                input.focus();
            });
        }

        function render(box, d, question) {
            box.textContent = d.answer || '';
            var meta = document.createElement('div');
            meta.className = 'meta';
            var bits = [];
            if (d.title) {
                bits.push('来源：<a href="' + CTX + '/kb/detail?id=' + d.articleId + '">' + esc(d.title) + '</a>');
            }
            if (d.score) bits.push('相关度 ' + d.score);
            bits.push(d.source === 'LLM' ? '大模型生成' : '知识库检索');
            meta.innerHTML = bits.join(' · ');
            box.appendChild(meta);

            if (d.related && d.related.length) {
                var rel = document.createElement('div');
                rel.className = 'rel';
                d.related.forEach(function (t) {
                    var s = document.createElement('span');
                    s.setAttribute('data-q', t);
                    s.textContent = t;
                    rel.appendChild(s);
                });
                box.appendChild(rel);
            }
        }

        function addMsg(who, text) {
            var div = document.createElement('div');
            div.className = 'msg ' + who;
            div.textContent = text;
            log.appendChild(div);
            log.scrollTop = log.scrollHeight;
            return div;
        }
    }

    // ---------------------------------------------------------------- 未读角标
    function initUnread() {
        var dot = document.getElementById('unreadDot');
        if (!dot) return;
        var count = parseInt(dot.getAttribute('data-count') || '0', 10);
        if (count > 0) {
            dot.textContent = count > 99 ? '99+' : count;
        } else {
            dot.classList.add('zero');
        }
    }
})();

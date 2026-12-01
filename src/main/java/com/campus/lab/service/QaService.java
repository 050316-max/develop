package com.campus.lab.service;

import com.campus.lab.common.BizException;
import com.campus.lab.common.Dates;
import com.campus.lab.common.Row;
import com.campus.lab.common.Str;
import com.campus.lab.dao.ArticleDao;
import com.campus.lab.dao.QaDao;
import com.campus.lab.qa.Answerer;
import com.campus.lab.qa.LlmClient;
import com.campus.lab.qa.SearchIndex;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 智能问答：检索 → 生成 → 记录。
 *
 * <p>配置了大模型（lab.llm.url/key）时走 RAG：先用本地索引找出最相关的 3 篇文章，
 * 把它们作为资料交给模型归纳；未配置或调用失败时直接用本地抽取式答案，
 * 保证系统在任何网络环境下都能回答。</p>
 */
public final class QaService {

    private QaService() {
    }

    public static Map<String, Object> ask(long userId, String question) {
        String q = Str.trim(question);
        if (q.isEmpty()) {
            throw new BizException("请输入问题");
        }
        if (q.length() > 200) {
            q = q.substring(0, 200);
        }

        SearchIndex idx = KnowledgeService.index();
        Answerer.Result local = Answerer.local(q, idx);
        Answerer.Result result = local;

        if (LlmClient.enabled() && local.articleId() > 0) {
            String context = buildContext(idx, q);
            String ai = LlmClient.chat(q, context);
            if (ai != null) {
                result = new Answerer.Result(ai, local.articleId(), local.title(), local.score(),
                        local.relatedTitles(), "LLM");
            }
        }

        QaDao.log(userId, q, result.answer(), result.articleId(), result.score(), result.source());

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("answer", result.answer());
        m.put("articleId", result.articleId());
        m.put("title", result.title());
        m.put("score", Math.round(result.score() * 100) / 100.0);
        m.put("source", result.source());
        m.put("related", result.relatedTitles());
        m.put("time", Dates.fmt(Dates.now()));
        return m;
    }

    /** 取前 3 篇命中的正文片段作为大模型资料（控制在 3000 字内，避免超出上下文）。 */
    private static String buildContext(SearchIndex idx, String question) {
        List<SearchIndex.Hit> hits = idx.search(question, 3);
        StringBuilder sb = new StringBuilder();
        int budget = 3000;
        for (SearchIndex.Hit h : hits) {
            String body = Str.cut(h.content, 900);
            if (sb.length() + body.length() > budget) {
                body = Str.cut(body, Math.max(120, budget - sb.length()));
            }
            sb.append("【").append(h.title).append("】\n").append(body).append("\n\n");
            if (sb.length() >= budget) {
                break;
            }
        }
        return sb.toString();
    }

    public static List<Row> recent(long userId, int limit) {
        return QaDao.recent(userId, limit);
    }

    public static List<Row> hot(int limit) {
        return QaDao.hot(limit);
    }

    /** 提问页的推荐问题：优先取知识库标题，兜底用固定问题。 */
    public static List<String> suggestions() {
        List<String> out = new ArrayList<>();
        for (Row a : ArticleDao.hot(5)) {
            String t = a.str("title");
            if (!t.isBlank()) {
                out.add(t);
            }
        }
        if (out.isEmpty()) {
            out.add("实验设备借用流程是什么？");
            out.add("设备逾期了怎么处理？");
            out.add("借用期限最长多久？");
        }
        return out;
    }

    /** 问答质量指标，用于统计面板。 */
    public static Row quality() {
        long total = QaDao.countAll();
        long matched = QaDao.countMatched();
        Row r = new Row();
        r.put("total", total);
        r.put("matched", matched);
        r.put("hitRate", total == 0 ? 0 : Math.round(matched * 100.0 / total));
        return r;
    }
}

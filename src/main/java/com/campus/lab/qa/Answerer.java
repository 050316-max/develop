package com.campus.lab.qa;

import com.campus.lab.common.Row;
import com.campus.lab.common.Str;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 答案生成：从命中文章里抽取最相关的句子拼成回答，并给出参考来源。
 *
 * <p>这是「无大模型也能答」的底座；配置了大模型接口时，
 * 由 {@link LlmClient} 在这些检索结果之上做归纳（RAG 的简化版）。</p>
 */
public final class Answerer {

    /** 问答结果。 */
    public record Result(String answer,
                         long articleId,
                         String title,
                         double score,
                         List<String> relatedTitles,
                         String source) {
    }

    private static final double MIN_SCORE = 0.9;

    private Answerer() {
    }

    public static Result local(String question, SearchIndex index) {
        List<SearchIndex.Hit> hits = index.search(question, 5);
        if (hits.isEmpty() || hits.get(0).score < MIN_SCORE) {
            return fallback(index, hits);
        }
        SearchIndex.Hit best = hits.get(0);
        List<String> qTokens = Tokenizer.tokens(question);
        String answer = compose(best, qTokens, question);

        List<String> related = new ArrayList<>();
        for (int i = 1; i < hits.size(); i++) {
            related.add(hits.get(i).title);
        }
        return new Result(answer, best.id, best.title, best.score, related, "LOCAL");
    }

    /** 取命中文章中最相关的 2~3 句。 */
    private static String compose(SearchIndex.Hit hit, List<String> qTokens, String question) {
        List<String> sentences = Tokenizer.sentences(hit.content);
        if (sentences.isEmpty()) {
            return "根据知识库《" + hit.title + "》：" + Str.cut(hit.content, 200);
        }

        // 问题在问"多久/几点"还是"多少钱"，决定哪类句子更该被选中
        boolean asksTime = question.matches(".*(几点|多久|多长时间|期限|时限|什么时候|多少天|几天|时间).*");
        boolean asksMoney = question.matches(".*(钱|罚金|赔偿|费用|价格|赔).*");

        record Scored(int idx, String text, double score) {
        }
        List<Scored> scored = new ArrayList<>();
        for (int i = 0; i < sentences.size(); i++) {
            String s = sentences.get(i);
            if (s.length() < 8) {
                // 太短的片段多半是小标题，跳过
                continue;
            }
            boolean hasTime = s.matches(".*\\d{1,2}:\\d{2}.*");
            boolean hasDigit = s.matches(".*\\d+.*");
            boolean hasUnit = s.matches(".*(天|日|元|%|小时|分钟|工作日|台|次).*");

            double sc = 0;
            for (String t : qTokens) {
                if (s.contains(t)) {
                    sc += 1.0 + t.length() * 0.5;
                }
            }
            // 规则型句子（带数字/时间/金额）比泛泛而谈的句子更有价值
            if (hasDigit) {
                sc += 1.5;
            }
            if (hasTime) {
                sc += 2.0;
            }
            if (hasUnit) {
                sc += 0.8;
            }
            if (asksTime && (hasTime || hasUnit)) {
                sc += 2.5;
            }
            if (asksMoney && s.contains("元")) {
                sc += 2.0;
            }
            // 纯标题式短句降权
            if (s.matches("^[一二三四五六七八九十]+[、.．].{0,14}$")) {
                sc -= 1.6;
            }
            if (s.matches("^[（(]?\\d+[)）.、].{0,10}$")) {
                sc -= 1.2;
            }
            if (sc > 0) {
                scored.add(new Scored(i, s, sc));
            }
        }
        scored.sort((a, b) -> Double.compare(b.score, a.score));

        // 只保留与最佳句子分数接近的，避免把"顺带提到"的句子也列出来
        Set<Integer> picked = new LinkedHashSet<>();
        if (!scored.isEmpty()) {
            double bestScore = scored.get(0).score;
            for (Scored sc : scored) {
                if (picked.size() >= 3) {
                    break;
                }
                if (sc.score >= bestScore * 0.55) {
                    picked.add(sc.idx);
                }
            }
        }
        if (picked.isEmpty()) {
            // 没有任何句子命中，退化为文章摘要
            String summary = hit.summary.isBlank() ? Str.cut(hit.content, 180) : hit.summary;
            return "根据知识库《" + hit.title + "》：" + summary;
        }
        List<Integer> ordered = new ArrayList<>(picked);
        ordered.sort(Integer::compareTo);

        StringBuilder sb = new StringBuilder();
        sb.append("根据知识库《").append(hit.title).append("》的说明：\n\n");
        for (int i : ordered) {
            sb.append("· ").append(sentences.get(i)).append('\n');
        }
        sb.append("\n以上内容摘自知识库，如需完整条款可查看原文。");
        return sb.toString();
    }

    private static Result fallback(SearchIndex index, List<SearchIndex.Hit> hits) {
        List<String> related = new ArrayList<>();
        for (int i = 0; i < Math.min(3, hits.size()); i++) {
            related.add(hits.get(i).title);
        }
        StringBuilder sb = new StringBuilder("暂时没有找到与该问题匹配的知识条目。");
        sb.append("\n你可以换个说法，或试试：");
        if (!related.isEmpty()) {
            for (String t : related) {
                sb.append("\n· ").append(t);
            }
        } else {
            sb.append("\n· 实验设备借用流程\n· 归还与逾期处理规则");
        }
        sb.append("\n\n也可以直接在「知识库」中按关键词检索。");
        return new Result(sb.toString(), 0L, "", 0, related, "LOCAL");
    }
}

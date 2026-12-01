package com.campus.lab.qa;

import com.campus.lab.common.Row;
import com.campus.lab.common.Str;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 内存倒排索引（TF-IDF 打分）。
 *
 * <p>文档量在千级以内，全量建索引只要几十毫秒，所以不做持久化，
 * 用「文章变更置脏 + 下次查询重建」的懒加载策略。</p>
 */
public final class SearchIndex {

    /** 一条检索命中。 */
    public static final class Hit {
        public final long id;
        public final String title;
        public final String category;
        public final String summary;
        public final String content;
        public final double score;

        Hit(long id, String title, String category, String summary, String content, double score) {
            this.id = id;
            this.title = title;
            this.category = category;
            this.summary = summary;
            this.content = content;
            this.score = score;
        }
    }

    private final Map<String, Map<Long, Double>> postings = new HashMap<>();
    private final Map<Long, Row> docs = new LinkedHashMap<>();
    private final Set<String> vocabulary = new HashSet<>();

    private SearchIndex() {
    }

    public static SearchIndex build(List<Row> articles) {
        SearchIndex idx = new SearchIndex();
        for (Row a : articles) {
            long id = a.lng("id");
            idx.docs.put(id, a);
            String title = a.str("title");
            String tags = a.str("tags");
            String summary = a.str("summary");
            String content = a.str("content");
            Map<String, Double> tf = new HashMap<>();
            countInto(tf, title, 3.0);
            countInto(tf, tags, 2.5);
            countInto(tf, summary, 1.6);
            countInto(tf, content, 1.0);
            for (Map.Entry<String, Double> e : tf.entrySet()) {
                idx.postings.computeIfAbsent(e.getKey(), k -> new HashMap<>()).put(id, e.getValue());
                idx.vocabulary.add(e.getKey());
            }
        }
        return idx;
    }

    private static void countInto(Map<String, Double> tf, String text, double weight) {
        if (Str.blank(text)) {
            return;
        }
        for (String t : Tokenizer.tokens(text)) {
            tf.merge(t, weight, Double::sum);
        }
    }

    public int size() {
        return docs.size();
    }

    public Set<String> vocabulary() {
        return vocabulary;
    }

    public Row doc(long id) {
        return docs.get(id);
    }

    /** 检索：返回按相关度降序的命中列表。 */
    public List<Hit> search(String question, int limit) {
        List<Hit> result = new ArrayList<>();
        List<String> qTokens = Tokenizer.tokens(question);
        if (qTokens.isEmpty() || docs.isEmpty()) {
            return result;
        }
        int n = docs.size();
        Map<Long, Double> scores = new HashMap<>();
        Map<Long, Set<String>> matched = new HashMap<>();

        for (String t : qTokens) {
            Map<Long, Double> posting = postings.get(t);
            if (posting == null) {
                continue;
            }
            double idf = Math.log(1.0 + (double) n / (1.0 + posting.size()));
            for (Map.Entry<Long, Double> e : posting.entrySet()) {
                double tf = e.getValue();
                scores.merge(e.getKey(), (1.0 + Math.log(tf)) * idf, Double::sum);
                matched.computeIfAbsent(e.getKey(), k -> new HashSet<>()).add(t);
            }
        }

        for (Map.Entry<Long, Double> e : scores.entrySet()) {
            long id = e.getKey();
            Row doc = docs.get(id);
            String title = doc.str("title");
            double score = e.getValue();

            // 标题命中加权：标题里的词最能代表文章主题
            for (String t : matched.getOrDefault(id, Set.of())) {
                if (title.contains(t)) {
                    score += Math.log(1.0 + (double) n / (1.0 + postings.getOrDefault(t, Map.of()).size())) * 1.6;
                }
            }
            // 归一化，避免长问题天然得分高
            score = score / Math.sqrt(qTokens.size());
            // 覆盖率加成
            score *= 0.7 + 0.6 * Tokenizer.coverage(qTokens, title + " " + doc.str("summary") + " " + doc.str("content"));

            result.add(new Hit(id, title, doc.str("category"), doc.str("summary"), doc.str("content"), score));
        }

        result.sort(Comparator.comparingDouble((Hit h) -> h.score).reversed());
        return result.size() > limit ? new ArrayList<>(result.subList(0, limit)) : result;
    }
}

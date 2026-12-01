package com.campus.lab.qa;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 轻量中文分词器。
 *
 * <p>不引入第三方分词库（离线环境无依赖），采用「汉字二元切分 + 英文/数字整词」：
 * 对检索式问答来说，二元切分已能覆盖绝大多数校园问答的匹配需求，
 * 例如「借用实验设备」→ 借用 / 用实 / 实验 / 验设 / 设备，其中有效词会命中索引。</p>
 */
public final class Tokenizer {

    private static final Pattern SPLIT = Pattern.compile("[^\\p{IsHan}a-zA-Z0-9]+");

    /** 无检索意义的虚词/疑问词，整词与单字两级过滤。 */
    private static final Set<String> STOP = Set.of(
            "的", "了", "吗", "呢", "啊", "吧", "呀", "着", "过", "和", "与", "及", "或",
            "是", "在", "有", "我", "你", "您", "他", "她", "它", "们", "这", "那", "个",
            "一", "下", "上", "就", "都", "也", "还", "要", "会", "能", "被", "把", "对",
            "请问", "如何", "怎么", "怎样", "什么", "哪些", "哪个", "是否", "可以", "需要",
            "能不", "不能", "有没有", "多少", "为什么", "介绍", "一下", "告诉", "想问");

    private Tokenizer() {
    }

    /** 文本 → 去重后的检索词列表。 */
    public static List<String> tokens(String text) {
        List<String> out = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return out;
        }
        String s = text.toLowerCase(Locale.ROOT);
        for (String run : SPLIT.split(s)) {
            if (run.isEmpty()) {
                continue;
            }
            int i = 0;
            while (i < run.length()) {
                int cp = run.codePointAt(i);
                int len = Character.charCount(cp);
                if (isHan(cp)) {
                    int j = i;
                    while (j < run.length()) {
                        int c2 = run.codePointAt(j);
                        if (!isHan(c2)) {
                            break;
                        }
                        j += Character.charCount(c2);
                    }
                    String han = run.substring(i, j);
                    addHan(out, han);
                    i = j;
                } else {
                    int j = i;
                    while (j < run.length() && !isHan(run.codePointAt(j))) {
                        j += Character.charCount(run.codePointAt(j));
                    }
                    String word = run.substring(i, j);
                    if (word.length() >= 2) {
                        addWord(out, word);
                    }
                    i = j;
                }
                if (len <= 0) {
                    break;
                }
            }
        }
        return out;
    }

    /** 只保留在词典（索引）中出现过的词，减少噪声。 */
    public static List<String> filter(List<String> tokens, Set<String> vocabulary) {
        List<String> out = new ArrayList<>();
        for (String t : tokens) {
            if (vocabulary == null || vocabulary.contains(t)) {
                out.add(t);
            }
        }
        return out;
    }

    private static void addHan(List<String> out, String han) {
        if (han.length() >= 2 && han.length() <= 8) {
            addWord(out, han);
        }
        for (int i = 0; i + 2 <= han.length(); i++) {
            addWord(out, han.substring(i, i + 2));
        }
    }

    private static void addWord(List<String> out, String w) {
        if (w.isEmpty() || STOP.contains(w)) {
            return;
        }
        if (!out.contains(w)) {
            out.add(w);
        }
    }

    private static boolean isHan(int cp) {
        return Character.UnicodeScript.of(cp) == Character.UnicodeScript.HAN;
    }

    /** 取正文里包含查询词的句子，用于答案摘要。 */
    public static List<String> sentences(String text) {
        List<String> list = new ArrayList<>();
        if (text == null) {
            return list;
        }
        for (String s : text.replace("\r\n", "\n").split("(?<=[。！？；!?;\\n])")) {
            String t = s.trim();
            if (!t.isEmpty()) {
                list.add(t);
            }
        }
        return list;
    }

    /** 查询词覆盖度：命中词数 / 查询词数。 */
    public static double coverage(List<String> queryTokens, String text) {
        if (queryTokens.isEmpty() || text == null) {
            return 0;
        }
        Set<String> hit = new HashSet<>();
        for (String t : queryTokens) {
            if (text.contains(t)) {
                hit.add(t);
            }
        }
        return (double) hit.size() / queryTokens.size();
    }
}

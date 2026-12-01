package com.campus.lab.common;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/** 字符串 / 数字转换小工具。 */
public final class Str {

    private Str() {
    }

    public static boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean notBlank(String s) {
        return !blank(s);
    }

    public static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    public static String nvl(String s) {
        return s == null ? "" : s;
    }

    public static String nvl(String s, String def) {
        return blank(s) ? def : s;
    }

    public static long toLong(Object o, long def) {
        if (o == null) {
            return def;
        }
        if (o instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(o).trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static int toInt(Object o, int def) {
        return (int) toLong(o, def);
    }

    /** HTML 转义，防止 XSS。JSP 中通过 EL 函数 f:esc() 调用。 */
    public static String esc(String s) {
        if (s == null || s.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String cut(String s, int max) {
        if (s == null) {
            return "";
        }
        String t = s.replaceAll("\\s+", " ").trim();
        return t.length() <= max ? t : t.substring(0, max) + "…";
    }

    public static String join(Collection<String> items, String sep) {
        if (items == null || items.isEmpty()) {
            return "";
        }
        return String.join(sep, items);
    }

    public static List<String> split(String s, String sep) {
        List<String> list = new ArrayList<>();
        if (blank(s)) {
            return list;
        }
        for (String p : s.split(sep)) {
            String t = p.trim();
            if (!t.isEmpty()) {
                list.add(t);
            }
        }
        return list;
    }

    /** 逗号分隔的关键词 → 去重小写列表。 */
    public static List<String> tags(String s) {
        List<String> out = new ArrayList<>();
        for (String t : split(s, "[,，;；\\s]+")) {
            String v = t.toLowerCase();
            if (!out.contains(v)) {
                out.add(v);
            }
        }
        return out;
    }

    public static String firstChar(String s) {
        if (blank(s)) {
            return "?";
        }
        return s.trim().substring(0, 1).toUpperCase();
    }

    public static List<String> list(String... items) {
        return new ArrayList<>(Arrays.asList(items));
    }
}

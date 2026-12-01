package com.campus.lab.common;

/**
 * 暴露给 JSP EL 的函数（见 WEB-INF/tlds/lab.tld）。
 * 所有方法必须是 public static。
 */
public final class WebFunctions {

    private WebFunctions() {
    }

    /** HTML 转义，输出用户内容时必用，防 XSS。 */
    public static String esc(Object v) {
        return Str.esc(v == null ? "" : String.valueOf(v));
    }

    /** yyyy-MM-dd HH:mm */
    public static String dt(Object v) {
        return Dates.fmt(Dates.toLdt(v));
    }

    /** yyyy-MM-dd */
    public static String d(Object v) {
        return Dates.fmtDate(Dates.toLdt(v));
    }

    public static String ago(Object v) {
        return Dates.ago(v);
    }

    /** 金额：保留两位小数 */
    public static String money(Object v) {
        return Dates.money(v);
    }

    public static String cut(Object v, int len) {
        return Str.esc(Str.cut(v == null ? "" : String.valueOf(v), len));
    }

    /** 借用状态中文名 */
    public static String bstatus(Object v) {
        return Dict.of(Dict.BORROW, v);
    }

    /** 用户角色中文名 */
    public static String role(Object v) {
        return Dict.of(Dict.ROLE, v);
    }

    /** 设备状态中文名 */
    public static String estatus(Object v) {
        return Dict.of(Dict.EQUIP, v);
    }

    /** 知识库文章状态 */
    public static String astatus(Object v) {
        return Dict.of(Dict.ARTICLE, v);
    }

    public static String ntype(Object v) {
        return Dict.of(Dict.NOTIFY, v);
    }

    /** 状态 → CSS 徽章后缀 */
    public static String cls(Object v) {
        return Dict.cls(v);
    }

    public static boolean overdue(Object v) {
        java.time.LocalDateTime t = Dates.toLdt(v);
        return t != null && t.isBefore(java.time.LocalDateTime.now());
    }

    /** 文章正文：转义后按空行分段，保留换行。 */
    public static String para(Object v) {
        String raw = v == null ? "" : String.valueOf(v).replace("\r\n", "\n");
        if (raw.isBlank()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String block : raw.split("\n\\s*\n")) {
            String t = block.trim();
            if (t.isEmpty()) {
                continue;
            }
            sb.append("<p>").append(Str.esc(t).replace("\n", "<br/>")).append("</p>");
        }
        return sb.toString();
    }

    /** 头像文字：取名字首字。 */
    public static String avatar(Object v) {
        return Str.firstChar(v == null ? "" : String.valueOf(v));
    }

    /** 百分比（0~100 整数），用于 CSS 条形图。 */
    public static int pct(Object part, Object total) {
        double p = Str.toLong(part, 0);
        double t = Str.toLong(total, 0);
        if (t <= 0) {
            return 0;
        }
        int v = (int) Math.round(p * 100 / t);
        return Math.max(0, Math.min(100, v));
    }

    /** 借用剩余天数（负数表示已逾期） */
    public static long remainDays(Object due) {
        java.time.LocalDateTime t = Dates.toLdt(due);
        if (t == null) {
            return 0;
        }
        long minutes = java.time.Duration.between(java.time.LocalDateTime.now(), t).toMinutes();
        return (long) Math.floor(minutes / (24.0 * 60));
    }

    /** 逗号分隔的标签串 → 列表，供页面循环渲染。 */
    public static java.util.List<String> split(Object v) {
        return Str.tags(v == null ? "" : String.valueOf(v));
    }

    /** 集合中某字段的最大值，用于把数值换算成条形图高度。 */
    public static int max(Object items, Object key) {
        if (!(items instanceof java.util.Collection<?> list) || key == null) {
            return 1;
        }
        int max = 0;
        String k = String.valueOf(key);
        for (Object o : list) {
            if (o instanceof java.util.Map<?, ?> m) {
                Object v = m.get(k);
                int n = Str.toInt(v, 0);
                if (n > max) {
                    max = n;
                }
            }
        }
        return Math.max(1, max);
    }
}

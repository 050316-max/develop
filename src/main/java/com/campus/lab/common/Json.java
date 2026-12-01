package com.campus.lab.common;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Map;

/**
 * 极简 JSON 序列化器（零第三方依赖）。
 * 只覆盖本系统需要的类型：字符串/数字/布尔/Map/集合/数组/时间。
 */
public final class Json {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Json() {
    }

    /** 构造对象：Json.obj("code", 0, "msg", "ok") */
    public static String obj(Object... kv) {
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i + 1 < kv.length; i += 2) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(quote(String.valueOf(kv[i]))).append(':').append(value(kv[i + 1]));
        }
        return sb.append('}').toString();
    }

    public static String value(Object o) {
        if (o == null) {
            return "null";
        }
        if (o instanceof Boolean b) {
            return b.toString();
        }
        if (o instanceof BigDecimal bd) {
            return bd.toPlainString();
        }
        if (o instanceof Double d) {
            return (d.isNaN() || d.isInfinite()) ? "null" : d.toString();
        }
        if (o instanceof Float f) {
            return (f.isNaN() || f.isInfinite()) ? "null" : f.toString();
        }
        if (o instanceof Number n) {
            return n.toString();
        }
        if (o instanceof LocalDateTime t) {
            return quote(t.format(DT));
        }
        if (o instanceof Map<?, ?> m) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append(quote(String.valueOf(e.getKey()))).append(':').append(value(e.getValue()));
            }
            return sb.append('}').toString();
        }
        if (o instanceof Collection<?> c) {
            return array(c);
        }
        if (o instanceof Object[] a) {
            return array(java.util.Arrays.asList(a));
        }
        return quote(o.toString());
    }

    private static String array(Iterable<?> items) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Object it : items) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append(value(it));
        }
        return sb.append(']').toString();
    }

    public static String quote(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 16).append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '<' -> sb.append("\\u003c");
                case '>' -> sb.append("\\u003e");
                case '&' -> sb.append("\\u0026");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }
}

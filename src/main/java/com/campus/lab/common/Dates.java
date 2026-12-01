package com.campus.lab.common;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** 时间与金额格式化工具。 */
public final class Dates {

    public static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter D = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter HMS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");

    private static final String[] PATTERNS = {
            "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd'T'HH:mm", "yyyy-MM-dd"
    };

    private Dates() {
    }

    public static String fmt(LocalDateTime t) {
        return t == null ? "" : t.format(DT);
    }

    public static String fmtDate(LocalDateTime t) {
        return t == null ? "" : t.format(D);
    }

    public static String fmtHms(LocalDateTime t) {
        return t == null ? "" : t.format(HMS);
    }

    /** 宽松解析：支持 yyyy-MM-dd、yyyy-MM-dd HH:mm、带 T 的 ISO 形式。 */
    public static LocalDateTime parse(String s) {
        if (Str.blank(s)) {
            return null;
        }
        String v = s.trim().replace('T', ' ');
        if (v.length() == 10) {
            v = v + " 00:00";
        }
        for (String p : PATTERNS) {
            try {
                return LocalDateTime.parse(s.trim(), DateTimeFormatter.ofPattern(p));
            } catch (DateTimeParseException ignored) {
                // 继续尝试下一个
            }
        }
        try {
            return LocalDateTime.parse(v.replace(' ', 'T'));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static LocalDateTime now() {
        return LocalDateTime.now().withSecond(0).withNano(0);
    }

    /** 把任意时间对象转成 LocalDateTime。 */
    public static LocalDateTime toLdt(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof LocalDateTime t) {
            return t;
        }
        if (o instanceof java.sql.Timestamp ts) {
            return ts.toLocalDateTime();
        }
        if (o instanceof java.util.Date d) {
            return LocalDateTime.ofInstant(d.toInstant(), java.time.ZoneId.systemDefault());
        }
        if (o instanceof LocalDate d) {
            return d.atStartOfDay();
        }
        return parse(String.valueOf(o));
    }

    /** 相差天数，向上取整（不足一天按一天算）。 */
    public static long daysBetween(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) {
            return 0;
        }
        long minutes = Duration.between(from, to).toMinutes();
        if (minutes <= 0) {
            return 0;
        }
        return (long) Math.ceil(minutes / (24.0 * 60));
    }

    /** 相对时间："刚刚 / 5 分钟前 / 3 小时前 / 2 天前 / 2026-01-02"。 */
    public static String ago(Object o) {
        LocalDateTime t = toLdt(o);
        if (t == null) {
            return "";
        }
        long sec = Duration.between(t, LocalDateTime.now()).getSeconds();
        if (sec < 60) {
            return "刚刚";
        }
        if (sec < 3600) {
            return (sec / 60) + " 分钟前";
        }
        if (sec < 86400) {
            return (sec / 3600) + " 小时前";
        }
        if (sec < 86400 * 7) {
            return (sec / 86400) + " 天前";
        }
        return t.format(D);
    }

    public static String money(Object o) {
        if (o == null) {
            return "0.00";
        }
        BigDecimal v;
        if (o instanceof BigDecimal bd) {
            v = bd;
        } else if (o instanceof Number n) {
            v = BigDecimal.valueOf(n.doubleValue());
        } else {
            try {
                v = new BigDecimal(String.valueOf(o));
            } catch (NumberFormatException e) {
                return "0.00";
            }
        }
        return v.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    public static String duration(LocalDateTime from, LocalDateTime to) {
        LocalDateTime a = from == null ? LocalDateTime.now() : from;
        LocalDateTime b = to == null ? LocalDateTime.now() : to;
        long h = Math.abs(Duration.between(a, b).toHours());
        if (h < 24) {
            return h + " 小时";
        }
        return (h / 24) + " 天";
    }
}

package com.campus.lab.config;

import jakarta.servlet.ServletContext;

/**
 * 运行参数。优先级：ServletContext 初始化参数 > 系统属性(-D...) > 默认值。
 * 这样既能改 web.xml，也能在启动脚本里用 -Dlab.fine.perDay=2 覆盖。
 */
public final class Cfg {

    /** 逾期罚金：元 / 天 / 件 */
    private static double finePerDay = 1.0;
    /** 单个用户同时进行中的借用上限 */
    private static int maxActiveBorrows = 3;
    /** 单次借用最长期限（天） */
    private static int maxBorrowDays = 14;
    /** 归还前多少小时发送到期提醒 */
    private static int dueSoonHours = 24;
    /** 定时扫描间隔（分钟） */
    private static int scanMinutes = 5;
    /** 可选的大模型问答接口（OpenAI 兼容）。留空则使用本地检索式问答。 */
    private static String llmUrl = "";
    private static String llmKey = "";
    private static String llmModel = "deepseek-chat";

    private Cfg() {
    }

    public static void init(ServletContext ctx) {
        finePerDay = dbl(ctx, "lab.fine.perDay", finePerDay);
        maxActiveBorrows = (int) dbl(ctx, "lab.borrow.maxActive", maxActiveBorrows);
        maxBorrowDays = (int) dbl(ctx, "lab.borrow.maxDays", maxBorrowDays);
        dueSoonHours = (int) dbl(ctx, "lab.dueSoon.hours", dueSoonHours);
        scanMinutes = (int) dbl(ctx, "lab.scan.minutes", scanMinutes);
        llmUrl = str(ctx, "lab.llm.url", llmUrl);
        llmKey = str(ctx, "lab.llm.key", llmKey);
        llmModel = str(ctx, "lab.llm.model", llmModel);
    }

    private static String str(ServletContext ctx, String key, String def) {
        String v = ctx == null ? null : ctx.getInitParameter(key);
        if (v == null || v.isBlank()) {
            v = System.getProperty(key);
        }
        return v == null || v.isBlank() ? def : v.trim();
    }

    private static double dbl(ServletContext ctx, String key, double def) {
        String v = str(ctx, key, null);
        if (v == null) {
            return def;
        }
        try {
            return Double.parseDouble(v);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static double finePerDay() {
        return finePerDay;
    }

    public static int maxActiveBorrows() {
        return maxActiveBorrows;
    }

    public static int maxBorrowDays() {
        return maxBorrowDays;
    }

    public static int dueSoonHours() {
        return dueSoonHours;
    }

    public static int scanMinutes() {
        return Math.max(1, scanMinutes);
    }

    public static String llmUrl() {
        return llmUrl;
    }

    public static String llmKey() {
        return llmKey;
    }

    public static String llmModel() {
        return llmModel;
    }

    public static boolean llmEnabled() {
        return !llmUrl.isBlank() && !llmKey.isBlank();
    }
}

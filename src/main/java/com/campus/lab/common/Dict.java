package com.campus.lab.common;

import java.util.LinkedHashMap;
import java.util.Map;

/** 枚举值 → 中文名称、CSS 徽章样式的字典表。 */
public final class Dict {

    public static final Map<String, String> ROLE = Map.of(
            "ADMIN", "管理员",
            "TEACHER", "教师",
            "STUDENT", "学生");

    public static final Map<String, String> BORROW = Map.of(
            "PENDING", "待审批",
            "APPROVED", "待领取",
            "BORROWED", "借用中",
            "OVERDUE", "已逾期",
            "RETURNED", "已归还",
            "REJECTED", "已驳回",
            "CANCELLED", "已取消");

    public static final Map<String, String> EQUIP = Map.of(
            "AVAILABLE", "可借",
            "MAINTENANCE", "维修中",
            "SCRAPPED", "已报废");

    public static final Map<String, String> ARTICLE = Map.of(
            "PUBLISHED", "已发布",
            "DRAFT", "草稿",
            "ARCHIVED", "已归档");

    public static final Map<String, String> NOTIFY = Map.of(
            "BORROW", "借用申请",
            "APPROVE", "审批结果",
            "DUE_SOON", "即将到期",
            "OVERDUE", "逾期提醒",
            "RETURN", "归还确认",
            "SYSTEM", "系统消息");

    /** 借用状态在什么阶段占用库存。 */
    public static final java.util.Set<String> OCCUPIES_STOCK =
            java.util.Set.of("APPROVED", "BORROWED", "OVERDUE");

    /** 进行中的借用（未结束）。 */
    public static final java.util.Set<String> ACTIVE = java.util.Set.of("PENDING", "APPROVED", "BORROWED", "OVERDUE");

    private Dict() {
    }

    public static String of(Map<String, String> dict, Object key) {
        if (key == null) {
            return "";
        }
        String k = String.valueOf(key);
        return dict.getOrDefault(k, k);
    }

    /** 状态 → CSS 类后缀（小写），用于徽章着色。 */
    public static String cls(Object key) {
        if (key == null) {
            return "unknown";
        }
        return String.valueOf(key).toLowerCase(java.util.Locale.ROOT);
    }

    /** 供 DDL 之外的统计使用：状态流转顺序。 */
    public static Map<String, String> borrowFlow() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("PENDING", "提交申请");
        m.put("APPROVED", "审批通过");
        m.put("BORROWED", "领取设备");
        m.put("RETURNED", "归还入库");
        return m;
    }
}

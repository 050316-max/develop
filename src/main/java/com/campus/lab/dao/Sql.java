package com.campus.lab.dao;

import java.util.ArrayList;
import java.util.List;

/** 动态条件拼装小工具：占位符一律用 ?，参数单独收集，杜绝字符串拼接注入。 */
final class Sql {

    private Sql() {
    }

    static final class W {
        private final StringBuilder sb = new StringBuilder(" WHERE 1=1 ");
        private final List<Object> args = new ArrayList<>();

        W eq(String col, Object v) {
            if (v != null && !"".equals(v)) {
                sb.append(" AND ").append(col).append(" = ? ");
                args.add(v);
            }
            return this;
        }

        W like(String cols, String v) {
            if (v != null && !v.isBlank()) {
                sb.append(" AND (").append(cols.replace(",", " LIKE ? OR ") + " LIKE ?").append(") ");
                for (int i = 0; i < cols.split(",").length; i++) {
                    args.add("%" + v.trim() + "%");
                }
            }
            return this;
        }

        W in(String col, List<?> values) {
            if (values != null && !values.isEmpty()) {
                sb.append(" AND ").append(col).append(" IN (");
                for (int i = 0; i < values.size(); i++) {
                    sb.append(i == 0 ? "?" : ",?");
                    args.add(values.get(i));
                }
                sb.append(") ");
            }
            return this;
        }

        W raw(String cond, Object... vals) {
            if (cond != null && !cond.isBlank()) {
                sb.append(" AND ").append(cond).append(' ');
                for (Object v : vals) {
                    args.add(v);
                }
            }
            return this;
        }

        String where() {
            return sb.toString();
        }

        Object[] params() {
            return args.toArray();
        }

        /** 在已有条件后再拼参数（用于 count 查询复用同一组条件）。 */
        Object[] paramsPlus(Object... extra) {
            List<Object> all = new ArrayList<>(args);
            for (Object o : extra) {
                all.add(o);
            }
            return all.toArray();
        }
    }
}

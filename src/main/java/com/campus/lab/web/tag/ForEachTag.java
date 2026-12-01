package com.campus.lab.web.tag;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

import java.io.IOException;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 循环标签：&lt;lab:forEach items="${page.rows}" var="r"&gt; ... &lt;/lab:forEach&gt;
 *
 * <p>项目刻意不引 JSTL（离线环境无依赖），用 JDK 自带的 SimpleTagSupport 实现等价能力。</p>
 */
public class ForEachTag extends SimpleTagSupport {

    private Object items;
    private String var;
    private String varStatus;

    public void setItems(Object items) {
        this.items = items;
    }

    public void setVar(String var) {
        this.var = var;
    }

    public void setVarStatus(String varStatus) {
        this.varStatus = varStatus;
    }

    @Override
    public void doTag() throws JspException, IOException {
        List<Object> list = toList(items);
        for (int i = 0; i < list.size(); i++) {
            getJspContext().setAttribute(var, list.get(i));
            if (varStatus != null) {
                getJspContext().setAttribute(varStatus, new LoopStatus(i, i == 0, i == list.size() - 1));
            }
            getJspBody().invoke(null);
        }
        if (varStatus != null) {
            getJspContext().removeAttribute(varStatus);
        }
    }

    private static List<Object> toList(Object src) {
        List<Object> out = new ArrayList<>();
        if (src == null) {
            return out;
        }
        if (src instanceof Collection<?> c) {
            out.addAll(c);
        } else if (src instanceof Map<?, ?> m) {
            out.addAll(m.values());
        } else if (src.getClass().isArray()) {
            int n = Array.getLength(src);
            for (int i = 0; i < n; i++) {
                out.add(Array.get(src, i));
            }
        } else if (src instanceof Iterable<?> it) {
            for (Object o : it) {
                out.add(o);
            }
        }
        return out;
    }

    /** 循环状态，用法同 JSTL 的 varStatus。 */
    public static class LoopStatus {
        private final int index;
        private final boolean first;
        private final boolean last;

        public LoopStatus(int index, boolean first, boolean last) {
            this.index = index;
            this.first = first;
            this.last = last;
        }

        public int getIndex() {
            return index;
        }

        public int getCount() {
            return index + 1;
        }

        public boolean isFirst() {
            return first;
        }

        public boolean isLast() {
            return last;
        }
    }
}

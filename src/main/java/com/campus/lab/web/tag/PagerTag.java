package com.campus.lab.web.tag;

import com.campus.lab.common.Page;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页条：&lt;lab:pager page="${page}"/&gt;
 *
 * <p>保留当前 URL 上除 page 之外的所有查询参数（关键词、分类、状态等），
 * 不在 JSP 里手工拼参数，避免中文关键词被重复编码。</p>
 */
public class PagerTag extends SimpleTagSupport {

    private Page<?> page;

    public void setPage(Page<?> page) {
        this.page = page;
    }

    @Override
    public void doTag() throws JspException, IOException {
        if (page == null || page.getTotal() <= 0) {
            return;
        }
        jakarta.servlet.jsp.PageContext pc = (jakarta.servlet.jsp.PageContext) getJspContext();
        HttpServletRequest req = (HttpServletRequest) pc.getRequest();
        if (req == null) {
            return;
        }

        Writer out = getJspContext().getOut();
        StringBuilder sb = new StringBuilder("<div class=\"pager\">");

        if (page.isHasPrev()) {
            sb.append(link(req, 1, "«", ""));
            sb.append(link(req, page.getPrevPage(), "‹", ""));
        } else {
            sb.append("<span class=\"disabled\">«</span><span class=\"disabled\">‹</span>");
        }

        for (Integer n : page.getWindow()) {
            if (n == page.getPageNo()) {
                sb.append("<span class=\"active\">").append(n).append("</span>");
            } else {
                sb.append(link(req, n, String.valueOf(n), ""));
            }
        }

        if (page.isHasNext()) {
            sb.append(link(req, page.getNextPage(), "›", ""));
            sb.append(link(req, page.getPages(), "»", ""));
        } else {
            sb.append("<span class=\"disabled\">›</span><span class=\"disabled\">»</span>");
        }

        sb.append("<span class=\"total\">共 ").append(page.getTotal()).append(" 条 · 第 ")
                .append(page.getPageNo()).append("/").append(page.getPages()).append(" 页</span>");
        sb.append("</div>");
        out.write(sb.toString());
    }

    private String link(HttpServletRequest req, int pageNo, String text, String cls) {
        return "<a class=\"" + cls + "\" href=\"" + url(req, pageNo) + "\">" + text + "</a>";
    }

    /** 复用原始 queryString（已编码），只替换 page 参数。 */
    private String url(HttpServletRequest req, int pageNo) {
        String qs = req.getQueryString();
        List<String> keep = new ArrayList<>();
        if (qs != null && !qs.isEmpty()) {
            for (String part : qs.split("&")) {
                if (part.isEmpty() || part.equals("page") || part.startsWith("page=")) {
                    continue;
                }
                keep.add(part);
            }
        }
        keep.add("page=" + pageNo);
        return req.getRequestURI() + "?" + String.join("&", keep);
    }
}

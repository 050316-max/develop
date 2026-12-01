package com.campus.lab.common;

import java.util.ArrayList;
import java.util.List;

/** 分页结果。JSP 里用 ${page.rows} / ${page.total} / ${page.pages} 直接访问。 */
public class Page<T> {

    private final List<T> rows;
    private final long total;
    private final int pageNo;
    private final int pageSize;

    public Page(List<T> rows, long total, int pageNo, int pageSize) {
        this.rows = rows == null ? new ArrayList<>() : rows;
        this.total = total;
        this.pageNo = Math.max(1, pageNo);
        this.pageSize = pageSize <= 0 ? 10 : pageSize;
    }

    public static <T> Page<T> empty(int pageNo, int pageSize) {
        return new Page<>(new ArrayList<>(), 0, pageNo, pageSize);
    }

    public List<T> getRows() {
        return rows;
    }

    public long getTotal() {
        return total;
    }

    public int getPageNo() {
        return pageNo;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getPages() {
        if (total <= 0) {
            return 1;
        }
        return (int) ((total + pageSize - 1) / pageSize);
    }

    public boolean isHasPrev() {
        return pageNo > 1;
    }

    public boolean isHasNext() {
        return pageNo < getPages();
    }

    public int getPrevPage() {
        return Math.max(1, pageNo - 1);
    }

    public int getNextPage() {
        return Math.min(getPages(), pageNo + 1);
    }

    /** 页码窗口：当前页前后各 2 页，供分页条渲染。 */
    public List<Integer> getWindow() {
        List<Integer> list = new ArrayList<>();
        int from = Math.max(1, pageNo - 2);
        int to = Math.min(getPages(), pageNo + 2);
        for (int i = from; i <= to; i++) {
            list.add(i);
        }
        return list;
    }

    public boolean isEmpty() {
        return rows.isEmpty();
    }

    public long getStart() {
        return total == 0 ? 0 : (long) (pageNo - 1) * pageSize + 1;
    }

    public long getEnd() {
        return Math.min(total, (long) pageNo * pageSize);
    }
}

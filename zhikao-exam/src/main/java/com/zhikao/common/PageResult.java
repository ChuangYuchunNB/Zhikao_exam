package com.zhikao.common;

import java.util.Collections;
import java.util.List;

/**
 * 通用分页结果封装。
 * 所有列表页统一使用该对象向 JSP 传递分页数据，避免每个模块重复计算页码。
 *
 * @param <T> 列表元素类型
 */
public class PageResult<T> {

    private List<T> list;
    private int total;
    private int pageNum;
    private int pageSize;
    private int totalPages;

    public PageResult(List<T> list, int total, int pageNum, int pageSize) {
        this.list = list == null ? Collections.<T>emptyList() : list;
        this.total = Math.max(total, 0);
        this.pageSize = pageSize <= 0 ? 10 : pageSize;
        this.totalPages = (this.total + this.pageSize - 1) / this.pageSize;
        if (this.totalPages == 0) {
            this.totalPages = 1;
        }
        int page = Math.max(pageNum, 1);
        if (page > this.totalPages) {
            page = this.totalPages;
        }
        this.pageNum = page;
    }

    public List<T> getList() {
        return list;
    }

    public int getTotal() {
        return total;
    }

    public int getPageNum() {
        return pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isHasPrev() {
        return pageNum > 1;
    }

    public boolean isHasNext() {
        return pageNum < totalPages;
    }

    public int getPrevPage() {
        return Math.max(pageNum - 1, 1);
    }

    public int getNextPage() {
        return Math.min(pageNum + 1, totalPages);
    }

    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}

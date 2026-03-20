package com.classpets.admin.vo;

import java.util.List;

public class ActivationCodePageVO {
    private List<ActivationCodeVO> list;
    private long total;
    private int page;
    private int pageSize;

    public List<ActivationCodeVO> getList() {
        return list;
    }

    public void setList(List<ActivationCodeVO> list) {
        this.list = list;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}

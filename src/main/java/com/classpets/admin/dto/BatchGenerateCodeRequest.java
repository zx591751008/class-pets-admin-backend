package com.classpets.admin.dto;

public class BatchGenerateCodeRequest {
    private Integer count;
    private Integer validDays;

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public Integer getValidDays() {
        return validDays;
    }

    public void setValidDays(Integer validDays) {
        this.validDays = validDays;
    }
}

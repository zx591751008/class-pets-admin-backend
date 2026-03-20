package com.classpets.admin.dto;

public class UpdateTeacherLicenseRequest {
    private Integer days;
    private Boolean permanent;

    public Integer getDays() {
        return days;
    }

    public void setDays(Integer days) {
        this.days = days;
    }

    public Boolean getPermanent() {
        return permanent;
    }

    public void setPermanent(Boolean permanent) {
        this.permanent = permanent;
    }
}

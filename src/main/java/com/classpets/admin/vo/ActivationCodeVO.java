package com.classpets.admin.vo;

import java.time.LocalDateTime;

public class ActivationCodeVO {
    private Long id;
    private String code;
    private Integer used;
    private Integer validDays;
    private Long usedBy;
    private String usedByUsername;
    private String usedByNickname;
    private LocalDateTime usedAt;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Integer getUsed() {
        return used;
    }

    public void setUsed(Integer used) {
        this.used = used;
    }

    public Integer getValidDays() {
        return validDays;
    }

    public void setValidDays(Integer validDays) {
        this.validDays = validDays;
    }

    public Long getUsedBy() {
        return usedBy;
    }

    public void setUsedBy(Long usedBy) {
        this.usedBy = usedBy;
    }

    public String getUsedByUsername() {
        return usedByUsername;
    }

    public void setUsedByUsername(String usedByUsername) {
        this.usedByUsername = usedByUsername;
    }

    public String getUsedByNickname() {
        return usedByNickname;
    }

    public void setUsedByNickname(String usedByNickname) {
        this.usedByNickname = usedByNickname;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

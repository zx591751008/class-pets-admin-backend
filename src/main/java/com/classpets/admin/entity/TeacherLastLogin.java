package com.classpets.admin.entity;

import java.time.LocalDateTime;

public class TeacherLastLogin {
    private Long teacherId;
    private LocalDateTime lastLoginAt;

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }
}

package com.classpets.admin.vo;

public class AdminLoginVO {
    private String token;
    private long expiresIn;
    private AdminUserVO user;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public AdminUserVO getUser() {
        return user;
    }

    public void setUser(AdminUserVO user) {
        this.user = user;
    }
}

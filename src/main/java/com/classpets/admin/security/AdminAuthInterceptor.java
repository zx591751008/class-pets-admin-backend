package com.classpets.admin.security;

import com.classpets.admin.common.BizException;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_ADMIN_ID = "adminId";
    public static final String ATTR_ADMIN_USERNAME = "adminUsername";

    private final AdminJwtService adminJwtService;

    public AdminAuthInterceptor(AdminJwtService adminJwtService) {
        this.adminJwtService = adminJwtService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new BizException(40101, "管理员未登录");
        }
        String token = auth.substring(7).trim();
        if (token.isEmpty()) {
            throw new BizException(40101, "管理员未登录");
        }

        Claims claims = adminJwtService.parseToken(token);
        Object type = claims.get("type");
        if (type == null || !"admin".equals(String.valueOf(type))) {
            throw new BizException(40101, "管理员令牌无效");
        }
        Long adminId = Long.parseLong(claims.getSubject());
        String username = String.valueOf(claims.get("username"));

        request.setAttribute(ATTR_ADMIN_ID, adminId);
        request.setAttribute(ATTR_ADMIN_USERNAME, username);
        return true;
    }
}

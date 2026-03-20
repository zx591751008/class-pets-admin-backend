package com.classpets.admin.security;

import com.classpets.admin.common.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AdminIpWhitelistInterceptor implements HandlerInterceptor {

    private final Set<String> ipWhitelist;

    public AdminIpWhitelistInterceptor(@Value("${admin.ip-whitelist:}") String ipWhitelistRaw) {
        this.ipWhitelist = Arrays.stream(ipWhitelistRaw.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (ipWhitelist.isEmpty()) {
            return true;
        }
        String clientIp = normalizeIp(resolveClientIp(request));
        if (!ipWhitelist.contains(clientIp)) {
            throw new BizException(40301, "当前IP不在后台白名单内");
        }
        return true;
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            int comma = forwarded.indexOf(',');
            return comma > -1 ? forwarded.substring(0, comma).trim() : forwarded.trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(realIp)) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    private String normalizeIp(String ip) {
        if (!StringUtils.hasText(ip)) {
            return "";
        }
        String normalized = ip.trim();
        if ("0:0:0:0:0:0:0:1".equals(normalized) || "::1".equals(normalized)) {
            return "127.0.0.1";
        }
        return normalized;
    }
}

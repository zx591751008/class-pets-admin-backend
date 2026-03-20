package com.classpets.admin.config;

import com.classpets.admin.security.AdminAuthInterceptor;
import com.classpets.admin.security.AdminIpWhitelistInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AdminAuthInterceptor adminAuthInterceptor;
    private final AdminIpWhitelistInterceptor adminIpWhitelistInterceptor;

    public WebConfig(AdminAuthInterceptor adminAuthInterceptor,
            AdminIpWhitelistInterceptor adminIpWhitelistInterceptor) {
        this.adminAuthInterceptor = adminAuthInterceptor;
        this.adminIpWhitelistInterceptor = adminIpWhitelistInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminIpWhitelistInterceptor)
                .addPathPatterns("/api/v1/admin/**")
                .excludePathPatterns("/api/v1/admin/health");

        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/api/v1/admin/**")
                .excludePathPatterns("/api/v1/admin/auth/login", "/api/v1/admin/health");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}

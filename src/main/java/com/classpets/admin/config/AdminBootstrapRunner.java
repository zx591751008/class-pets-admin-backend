package com.classpets.admin.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.classpets.admin.entity.AdminUser;
import com.classpets.admin.mapper.AdminUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final AdminUserMapper adminUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.init-username:}")
    private String initUsername;

    @Value("${admin.init-password:}")
    private String initPassword;

    public AdminBootstrapRunner(AdminUserMapper adminUserMapper, PasswordEncoder passwordEncoder) {
        this.adminUserMapper = adminUserMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        Long count = adminUserMapper.selectCount(new LambdaQueryWrapper<>());
        if (count != null && count > 0) {
            return;
        }

        String username = initUsername == null ? "" : initUsername.trim();
        String password = initPassword == null ? "" : initPassword.trim();
        if (username.isEmpty() || password.length() < 6) {
            log.warn("未检测到管理员账号，且未提供 admin.init-username / admin.init-password，跳过初始化");
            return;
        }

        AdminUser admin = new AdminUser();
        admin.setUsername(username);
        admin.setNickname("系统管理员");
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setStatus(1);
        adminUserMapper.insert(admin);
        log.info("已初始化管理员账号: {}", username);
    }
}

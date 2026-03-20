package com.classpets.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.classpets.admin.common.BizException;
import com.classpets.admin.entity.AdminUser;
import com.classpets.admin.mapper.AdminUserMapper;
import com.classpets.admin.security.AdminJwtService;
import com.classpets.admin.vo.AdminLoginVO;
import com.classpets.admin.vo.AdminUserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AdminAuthService {

    private final AdminUserMapper adminUserMapper;
    private final AdminJwtService adminJwtService;
    private final PasswordEncoder passwordEncoder;

    public AdminAuthService(AdminUserMapper adminUserMapper,
            AdminJwtService adminJwtService,
            PasswordEncoder passwordEncoder) {
        this.adminUserMapper = adminUserMapper;
        this.adminJwtService = adminJwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public AdminLoginVO login(String username, String password) {
        String account = username == null ? "" : username.trim();
        String pwd = password == null ? "" : password.trim();
        if (account.isEmpty() || pwd.isEmpty()) {
            throw new BizException(40001, "账号或密码不能为空");
        }

        AdminUser admin = adminUserMapper.selectOne(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, account)
                .last("limit 1"));
        if (admin == null || admin.getPasswordHash() == null) {
            throw new BizException(40101, "账号或密码错误");
        }
        if (!passwordEncoder.matches(pwd, admin.getPasswordHash())) {
            throw new BizException(40101, "账号或密码错误");
        }
        if (admin.getStatus() != null && admin.getStatus() == 0) {
            throw new BizException(40301, "管理员账号已禁用");
        }

        admin.setLastLoginAt(LocalDateTime.now());
        adminUserMapper.updateById(admin);

        String token = adminJwtService.generateToken(admin.getId(), admin.getUsername());
        AdminLoginVO vo = new AdminLoginVO();
        vo.setToken(token);
        vo.setExpiresIn(adminJwtService.getExpirationMs() / 1000);
        vo.setUser(toVO(admin));
        return vo;
    }

    private AdminUserVO toVO(AdminUser admin) {
        AdminUserVO vo = new AdminUserVO();
        vo.setId(admin.getId());
        vo.setUsername(admin.getUsername());
        vo.setNickname(admin.getNickname());
        vo.setStatus(admin.getStatus());
        vo.setLastLoginAt(admin.getLastLoginAt());
        return vo;
    }
}

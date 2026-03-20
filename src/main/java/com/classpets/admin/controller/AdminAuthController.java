package com.classpets.admin.controller;

import com.classpets.admin.common.ApiResponse;
import com.classpets.admin.dto.AdminLoginRequest;
import com.classpets.admin.service.AdminAuthService;
import com.classpets.admin.vo.AdminLoginVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/auth")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    public AdminAuthController(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    @PostMapping("/login")
    public ApiResponse<AdminLoginVO> login(@Validated @RequestBody AdminLoginRequest request) {
        return ApiResponse.ok(adminAuthService.login(request.getUsername(), request.getPassword()));
    }
}

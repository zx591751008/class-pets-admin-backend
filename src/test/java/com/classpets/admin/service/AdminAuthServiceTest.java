package com.classpets.admin.service;

import com.classpets.admin.common.BizException;
import com.classpets.admin.entity.AdminUser;
import com.classpets.admin.mapper.AdminUserMapper;
import com.classpets.admin.security.AdminJwtService;
import com.classpets.admin.vo.AdminLoginVO;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminAuthServiceTest {

    @Test
    void loginShouldReturnTokenForValidUser() {
        AdminUserMapper mapper = mock(AdminUserMapper.class);
        AdminJwtService jwtService = mock(AdminJwtService.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        AdminAuthService service = new AdminAuthService(mapper, jwtService, passwordEncoder);

        AdminUser admin = new AdminUser();
        admin.setId(11L);
        admin.setUsername("admin");
        admin.setNickname("ops");
        admin.setPasswordHash("hash");
        admin.setStatus(1);

        when(mapper.selectOne(any())).thenReturn(admin);
        when(passwordEncoder.matches("secret123", "hash")).thenReturn(true);
        when(jwtService.generateToken(11L, "admin")).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        AdminLoginVO result = service.login("admin", "secret123");

        assertEquals("jwt-token", result.getToken());
        assertEquals(3600L, result.getExpiresIn());
        assertNotNull(result.getUser());
        assertEquals("admin", result.getUser().getUsername());
        verify(mapper).updateById(admin);
    }

    @Test
    void loginShouldThrowWhenPasswordMismatch() {
        AdminUserMapper mapper = mock(AdminUserMapper.class);
        AdminJwtService jwtService = mock(AdminJwtService.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        AdminAuthService service = new AdminAuthService(mapper, jwtService, passwordEncoder);

        AdminUser admin = new AdminUser();
        admin.setPasswordHash("hash");
        admin.setStatus(1);
        when(mapper.selectOne(any())).thenReturn(admin);
        when(passwordEncoder.matches("bad", "hash")).thenReturn(false);

        BizException ex = assertThrows(BizException.class, () -> service.login("admin", "bad"));
        assertEquals(40101, ex.getCode());
    }

    @Test
    void loginShouldThrowWhenAdminDisabled() {
        AdminUserMapper mapper = mock(AdminUserMapper.class);
        AdminJwtService jwtService = mock(AdminJwtService.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        AdminAuthService service = new AdminAuthService(mapper, jwtService, passwordEncoder);

        AdminUser admin = new AdminUser();
        admin.setPasswordHash("hash");
        admin.setStatus(0);
        when(mapper.selectOne(any())).thenReturn(admin);
        when(passwordEncoder.matches("ok", "hash")).thenReturn(true);

        BizException ex = assertThrows(BizException.class, () -> service.login("admin", "ok"));
        assertEquals(40301, ex.getCode());
    }
}

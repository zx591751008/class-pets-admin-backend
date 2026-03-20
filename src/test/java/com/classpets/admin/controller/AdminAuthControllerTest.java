package com.classpets.admin.controller;

import com.classpets.admin.common.ApiResponse;
import com.classpets.admin.dto.AdminLoginRequest;
import com.classpets.admin.service.AdminAuthService;
import com.classpets.admin.vo.AdminLoginVO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminAuthControllerTest {

    @Test
    void loginShouldReturnApiResponseWithServiceData() {
        AdminAuthService authService = mock(AdminAuthService.class);
        AdminAuthController controller = new AdminAuthController(authService);

        AdminLoginRequest request = new AdminLoginRequest();
        request.setUsername("admin");
        request.setPassword("secret");

        AdminLoginVO vo = new AdminLoginVO();
        vo.setToken("token-1");
        when(authService.login("admin", "secret")).thenReturn(vo);

        ApiResponse<AdminLoginVO> response = controller.login(request);

        assertEquals(0, response.getCode());
        assertEquals("ok", response.getMessage());
        assertSame(vo, response.getData());
    }
}

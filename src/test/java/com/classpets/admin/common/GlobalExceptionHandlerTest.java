package com.classpets.admin.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBizShouldReturnBizError() {
        ApiResponse<Void> response = handler.handleBiz(new BizException(40301, "管理员账号已禁用"));

        assertEquals(40301, response.getCode());
        assertEquals("管理员账号已禁用", response.getMessage());
    }

    @Test
    void handleAnyShouldReturnServerErrorCode() {
        ApiResponse<Void> response = handler.handleAny(new RuntimeException("boom"));

        assertEquals(50001, response.getCode());
    }
}

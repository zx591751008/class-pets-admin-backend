package com.classpets.admin.security;

import com.classpets.admin.common.BizException;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminJwtServiceTest {

    @Test
    void generateAndParseTokenShouldWork() {
        AdminJwtService jwtService = new AdminJwtService("01234567890123456789012345678901", 60000L);

        String token = jwtService.generateToken(7L, "ops_admin");
        Claims claims = jwtService.parseToken(token);

        assertEquals("7", claims.getSubject());
        assertEquals("ops_admin", claims.get("username", String.class));
        assertEquals("admin", claims.get("type", String.class));
    }

    @Test
    void invalidTokenShouldThrowBizException() {
        AdminJwtService jwtService = new AdminJwtService("01234567890123456789012345678901", 60000L);

        BizException ex = assertThrows(BizException.class, () -> jwtService.parseToken("bad-token"));
        assertEquals(40101, ex.getCode());
        assertTrue(ex.getMessage().contains("登录已失效"));
    }
}

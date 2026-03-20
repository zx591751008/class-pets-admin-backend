package com.classpets.admin.config;

import com.classpets.admin.entity.AdminUser;
import com.classpets.admin.mapper.AdminUserMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminBootstrapRunnerTest {

    @Test
    void runShouldInsertInitAdminWhenNoUserExists() throws Exception {
        AdminUserMapper mapper = mock(AdminUserMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        AdminBootstrapRunner runner = new AdminBootstrapRunner(mapper, passwordEncoder);

        ReflectionTestUtils.setField(runner, "initUsername", "root_admin");
        ReflectionTestUtils.setField(runner, "initPassword", "secret123");

        when(mapper.selectCount(any())).thenReturn(0L);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-value");

        runner.run(null);

        ArgumentCaptor<AdminUser> captor = ArgumentCaptor.forClass(AdminUser.class);
        verify(mapper).insert(captor.capture());
        AdminUser inserted = captor.getValue();
        assertEquals("root_admin", inserted.getUsername());
        assertEquals("encoded-value", inserted.getPasswordHash());
        assertEquals(1, inserted.getStatus());
        assertTrue(inserted.getNickname().contains("管理员"));
    }

    @Test
    void runShouldSkipWhenUsersAlreadyExist() throws Exception {
        AdminUserMapper mapper = mock(AdminUserMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        AdminBootstrapRunner runner = new AdminBootstrapRunner(mapper, passwordEncoder);

        when(mapper.selectCount(any())).thenReturn(1L);

        runner.run(null);

        verify(mapper, never()).insert(any());
    }
}

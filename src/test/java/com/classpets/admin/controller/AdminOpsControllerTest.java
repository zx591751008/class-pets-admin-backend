package com.classpets.admin.controller;

import com.classpets.admin.common.ApiResponse;
import com.classpets.admin.service.AdminOpsService;
import com.classpets.admin.vo.AdminAuditLogVO;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminOpsControllerTest {

    @Test
    void healthShouldReturnOk() {
        AdminOpsService service = mock(AdminOpsService.class);
        AdminOpsController controller = new AdminOpsController(service);

        ApiResponse<String> response = controller.health();

        assertEquals(0, response.getCode());
        assertEquals("ok", response.getData());
    }

    @Test
    void listAuditLogsShouldUseDefaultLimitWhenNull() {
        AdminOpsService service = mock(AdminOpsService.class);
        AdminOpsController controller = new AdminOpsController(service);

        List<AdminAuditLogVO> logs = Collections.emptyList();
        when(service.listAuditLogs(100)).thenReturn(logs);

        ApiResponse<List<AdminAuditLogVO>> response = controller.listAuditLogs(null);

        verify(service).listAuditLogs(100);
        assertEquals(0, response.getCode());
        assertEquals(logs, response.getData());
    }
}

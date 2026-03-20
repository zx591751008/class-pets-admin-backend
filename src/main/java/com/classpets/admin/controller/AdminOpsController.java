package com.classpets.admin.controller;

import com.classpets.admin.common.ApiResponse;
import com.classpets.admin.dto.BatchGenerateCodeRequest;
import com.classpets.admin.dto.UpdateTeacherLicenseRequest;
import com.classpets.admin.dto.UpdateTeacherStatusRequest;
import com.classpets.admin.security.AdminAuthInterceptor;
import com.classpets.admin.service.AdminOpsService;
import com.classpets.admin.vo.ActivationCodeVO;
import com.classpets.admin.vo.ActivationCodePageVO;
import com.classpets.admin.vo.AdminAuditLogVO;
import com.classpets.admin.vo.TeacherVO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminOpsController {

    private static final DateTimeFormatter FILE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final AdminOpsService adminOpsService;

    public AdminOpsController(AdminOpsService adminOpsService) {
        this.adminOpsService = adminOpsService;
    }

    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.ok("ok");
    }

    @GetMapping("/teachers")
    public ApiResponse<List<TeacherVO>> listTeachers(@RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "status", required = false) Integer status) {
        return ApiResponse.ok(adminOpsService.listTeachers(keyword, status));
    }

    @PatchMapping("/teachers/{teacherId}/status")
    public ApiResponse<TeacherVO> updateTeacherStatus(@PathVariable Long teacherId,
            @RequestBody UpdateTeacherStatusRequest request,
            HttpServletRequest httpRequest) {
        return ApiResponse.ok(adminOpsService.updateTeacherStatus(
                teacherId,
                request == null ? null : request.getStatus(),
                currentAdminId(httpRequest),
                currentAdminUsername(httpRequest)));
    }

    @PatchMapping("/teachers/{teacherId}/license")
    public ApiResponse<TeacherVO> updateTeacherLicense(@PathVariable Long teacherId,
            @RequestBody UpdateTeacherLicenseRequest request,
            HttpServletRequest httpRequest) {
        return ApiResponse.ok(adminOpsService.updateTeacherLicense(
                teacherId,
                request,
                currentAdminId(httpRequest),
                currentAdminUsername(httpRequest)));
    }

    @PostMapping("/activation-codes/batch-generate")
    public ApiResponse<List<ActivationCodeVO>> batchGenerateCodes(@RequestBody BatchGenerateCodeRequest request,
            HttpServletRequest httpRequest) {
        return ApiResponse.ok(adminOpsService.batchGenerateCodes(request,
                currentAdminId(httpRequest),
                currentAdminUsername(httpRequest)));
    }

    @GetMapping("/activation-codes")
    public ApiResponse<ActivationCodePageVO> listCodes(@RequestParam(value = "used", required = false) Integer used,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "period", required = false) String period,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "pageSize", required = false) Integer pageSize,
            @RequestParam(value = "sort", required = false) String sort) {
        return ApiResponse.ok(adminOpsService.listCodes(used, keyword, period, page, pageSize, sort));
    }

    @DeleteMapping("/activation-codes/{codeId}")
    public ApiResponse<Void> deleteCode(@PathVariable Long codeId, HttpServletRequest httpRequest) {
        adminOpsService.deleteUnusedCode(codeId, currentAdminId(httpRequest), currentAdminUsername(httpRequest));
        return ApiResponse.ok();
    }

    @GetMapping("/activation-codes/export.csv")
    public ResponseEntity<byte[]> exportUnusedCodes(@RequestParam(value = "period", required = false) String period,
            HttpServletRequest httpRequest) {
        byte[] content = adminOpsService.exportUnusedCodesCsv(period,
                currentAdminId(httpRequest),
                currentAdminUsername(httpRequest));

        String safePeriod = period == null ? "all" : period.toLowerCase();
        String fileName = "activation-codes-unused-" + safePeriod + "-" + LocalDateTime.now().format(FILE_TIME_FORMATTER) + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + java.net.URLEncoder.encode(fileName, StandardCharsets.UTF_8))
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(content);
    }

    @GetMapping("/audit-logs")
    public ApiResponse<List<AdminAuditLogVO>> listAuditLogs(@RequestParam(value = "limit", required = false) Integer limit) {
        int queryLimit = limit == null ? 100 : limit;
        return ApiResponse.ok(adminOpsService.listAuditLogs(queryLimit));
    }

    private Long currentAdminId(HttpServletRequest request) {
        Object value = request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_ID);
        return value == null ? null : Long.parseLong(String.valueOf(value));
    }

    private String currentAdminUsername(HttpServletRequest request) {
        Object value = request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USERNAME);
        return value == null ? "" : String.valueOf(value);
    }
}

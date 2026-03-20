package com.classpets.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.classpets.admin.common.BizException;
import com.classpets.admin.dto.BatchGenerateCodeRequest;
import com.classpets.admin.dto.UpdateTeacherLicenseRequest;
import com.classpets.admin.entity.ActivationCode;
import com.classpets.admin.entity.AdminAuditLog;
import com.classpets.admin.entity.Teacher;
import com.classpets.admin.entity.TeacherLastLogin;
import com.classpets.admin.mapper.ActivationCodeMapper;
import com.classpets.admin.mapper.AdminAuditLogMapper;
import com.classpets.admin.mapper.TeacherDeviceTokenMapper;
import com.classpets.admin.mapper.TeacherMapper;
import com.classpets.admin.vo.ActivationCodeVO;
import com.classpets.admin.vo.ActivationCodePageVO;
import com.classpets.admin.vo.AdminAuditLogVO;
import com.classpets.admin.vo.TeacherVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminOpsService {

    private static final String FIXED_CODE_PREFIX = "CP";
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final DateTimeFormatter CSV_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TeacherMapper teacherMapper;
    private final TeacherDeviceTokenMapper teacherDeviceTokenMapper;
    private final ActivationCodeMapper activationCodeMapper;
    private final AdminAuditLogMapper adminAuditLogMapper;

    public AdminOpsService(TeacherMapper teacherMapper,
            TeacherDeviceTokenMapper teacherDeviceTokenMapper,
            ActivationCodeMapper activationCodeMapper,
            AdminAuditLogMapper adminAuditLogMapper) {
        this.teacherMapper = teacherMapper;
        this.teacherDeviceTokenMapper = teacherDeviceTokenMapper;
        this.activationCodeMapper = activationCodeMapper;
        this.adminAuditLogMapper = adminAuditLogMapper;
    }

    public List<TeacherVO> listTeachers(String keyword, Integer status) {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<Teacher>()
                .orderByDesc(Teacher::getCreatedAt);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Teacher::getUsername, keyword.trim())
                    .or().like(Teacher::getNickname, keyword.trim()));
        }
        if (status != null) {
            wrapper.eq(Teacher::getStatus, status);
        }
        List<Teacher> teachers = teacherMapper.selectList(wrapper);

        Map<Long, LocalDateTime> lastLoginMap = teacherDeviceTokenMapper.selectTeacherLastLogin()
                .stream()
                .collect(Collectors.toMap(TeacherLastLogin::getTeacherId, TeacherLastLogin::getLastLoginAt));

        return teachers.stream().map(t -> {
            TeacherVO vo = new TeacherVO();
            vo.setId(t.getId());
            vo.setUsername(t.getUsername());
            vo.setNickname(t.getNickname());
            vo.setStatus(t.getStatus());
            vo.setLicenseExpiresAt(t.getLicenseExpiresAt());
            vo.setCreatedAt(t.getCreatedAt());
            vo.setLastLoginAt(lastLoginMap.get(t.getId()));
            return vo;
        }).collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public TeacherVO updateTeacherStatus(Long teacherId, Integer status, Long operatorId, String operatorUsername) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException(40001, "status 仅支持 0 或 1");
        }

        Teacher teacher = teacherMapper.selectById(teacherId);
        if (teacher == null) {
            throw new BizException(40401, "教师账号不存在");
        }
        teacher.setStatus(status);
        teacherMapper.updateById(teacher);

        writeAudit(operatorId, operatorUsername, "teacher_status_update", "teacher", String.valueOf(teacherId),
                "{\"status\":" + status + "}");

        TeacherVO vo = new TeacherVO();
        vo.setId(teacher.getId());
        vo.setUsername(teacher.getUsername());
        vo.setNickname(teacher.getNickname());
        vo.setStatus(teacher.getStatus());
        vo.setLicenseExpiresAt(teacher.getLicenseExpiresAt());
        vo.setCreatedAt(teacher.getCreatedAt());
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public TeacherVO updateTeacherLicense(Long teacherId, UpdateTeacherLicenseRequest request,
            Long operatorId, String operatorUsername) {
        Teacher teacher = teacherMapper.selectById(teacherId);
        if (teacher == null) {
            throw new BizException(40401, "教师账号不存在");
        }

        boolean permanent = request != null && Boolean.TRUE.equals(request.getPermanent());
        if (permanent) {
            teacher.setLicenseExpiresAt(null);
        } else {
            Integer days = request == null ? null : request.getDays();
            if (days == null || days <= 0) {
                throw new BizException(40001, "days 需为正整数，或设置 permanent=true");
            }
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime base = teacher.getLicenseExpiresAt();
            if (base == null || base.isBefore(now)) {
                base = now;
            }
            teacher.setLicenseExpiresAt(base.plusDays(days));
        }

        teacherMapper.updateById(teacher);
        writeAudit(operatorId, operatorUsername, "teacher_license_update", "teacher", String.valueOf(teacherId),
                "{\"permanent\":" + permanent + ",\"days\":" + (request == null ? null : request.getDays()) + "}");

        TeacherVO vo = new TeacherVO();
        vo.setId(teacher.getId());
        vo.setUsername(teacher.getUsername());
        vo.setNickname(teacher.getNickname());
        vo.setStatus(teacher.getStatus());
        vo.setLicenseExpiresAt(teacher.getLicenseExpiresAt());
        vo.setCreatedAt(teacher.getCreatedAt());
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public List<ActivationCodeVO> batchGenerateCodes(BatchGenerateCodeRequest request,
            Long operatorId, String operatorUsername) {
        int count = request == null || request.getCount() == null ? 0 : request.getCount();
        if (count <= 0 || count > 500) {
            throw new BizException(40001, "count 范围需在 1-500");
        }
        Integer validDays = request.getValidDays();
        if (validDays != null && validDays != 1 && validDays != 180 && validDays != 365) {
            throw new BizException(40001, "有效期仅支持1天试用、180天、一年(365天)或永久");
        }

        List<ActivationCodeVO> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            ActivationCode code = new ActivationCode();
            code.setCode(generateUniqueCode());
            code.setUsed(0);
            code.setValidDays(validDays);
            activationCodeMapper.insert(code);
            result.add(toCodeVO(code));
        }

        writeAudit(operatorId, operatorUsername, "activation_code_batch_generate", "activation_code", "batch",
                "{\"count\":" + count + ",\"validDays\":" + validDays + ",\"format\":\"CP-XXXX-XXXX-XXXX\"}");
        return result;
    }

    public ActivationCodePageVO listCodes(Integer used, String keyword, String period, Integer page, Integer pageSize, String sort) {
        int safePage = page == null || page < 1 ? 1 : page;
        int safePageSize = pageSize == null ? 20 : Math.max(1, Math.min(pageSize, 200));
        int offset = (safePage - 1) * safePageSize;
        boolean asc = !"desc".equalsIgnoreCase(sort);
        String normalizedPeriod = normalizePeriod(period);

        LambdaQueryWrapper<ActivationCode> countWrapper = new LambdaQueryWrapper<>();
        if (used != null) {
            countWrapper.eq(ActivationCode::getUsed, used);
        }
        if (StringUtils.hasText(keyword)) {
            countWrapper.like(ActivationCode::getCode, keyword.trim());
        }
        applyPeriodFilter(countWrapper, normalizedPeriod);

        long total = Optional.ofNullable(activationCodeMapper.selectCount(countWrapper)).orElse(0L);

        LambdaQueryWrapper<ActivationCode> listWrapper = new LambdaQueryWrapper<ActivationCode>()
                .orderByAsc(asc, ActivationCode::getId)
                .orderByDesc(!asc, ActivationCode::getId)
                .last("limit " + offset + "," + safePageSize);
        if (used != null) {
            listWrapper.eq(ActivationCode::getUsed, used);
        }
        if (StringUtils.hasText(keyword)) {
            listWrapper.like(ActivationCode::getCode, keyword.trim());
        }
        applyPeriodFilter(listWrapper, normalizedPeriod);

        List<ActivationCode> codes = activationCodeMapper.selectList(listWrapper);

        Set<Long> teacherIds = codes.stream()
                .map(ActivationCode::getUsedBy)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, Teacher> teacherMap = teacherIds.isEmpty()
                ? Collections.emptyMap()
                : teacherMapper.selectBatchIds(teacherIds).stream()
                        .collect(Collectors.toMap(Teacher::getId, t -> t, (a, b) -> a));

        List<ActivationCodeVO> list = codes.stream()
                .map(code -> toCodeVO(code, teacherMap.get(code.getUsedBy())))
                .collect(Collectors.toList());

        ActivationCodePageVO pageVO = new ActivationCodePageVO();
        pageVO.setList(list);
        pageVO.setTotal(total);
        pageVO.setPage(safePage);
        pageVO.setPageSize(safePageSize);
        return pageVO;
    }

    public byte[] exportUnusedCodesCsv(String period, Long operatorId, String operatorUsername) {
        String normalized = normalizePeriod(period);

        LambdaQueryWrapper<ActivationCode> wrapper = new LambdaQueryWrapper<ActivationCode>()
                .eq(ActivationCode::getUsed, 0)
                .orderByDesc(ActivationCode::getId);

        if ("YEAR".equals(normalized)) {
            wrapper.eq(ActivationCode::getValidDays, 365);
        } else if ("DAY180".equals(normalized)) {
            wrapper.eq(ActivationCode::getValidDays, 180);
        } else if ("DAY1".equals(normalized)) {
            wrapper.eq(ActivationCode::getValidDays, 1);
        } else if ("PERMANENT".equals(normalized)) {
            wrapper.and(w -> w.isNull(ActivationCode::getValidDays)
                    .or().le(ActivationCode::getValidDays, 0));
        }

        List<ActivationCode> codes = activationCodeMapper.selectList(wrapper);

        StringBuilder sb = new StringBuilder();
        sb.append("ID,激活码,状态,有效期,创建时间\n");
        for (ActivationCode code : codes) {
            sb.append(code.getId() == null ? "" : code.getId()).append(',')
                    .append(csvEscape(code.getCode())).append(',')
                    .append("未使用").append(',')
                    .append(formatValidDaysLabel(code.getValidDays())).append(',')
                    .append(csvEscape(formatDateTime(code.getCreatedAt())))
                    .append('\n');
        }

        try {
            writeAudit(operatorId, operatorUsername,
                    "activation_code_export_unused",
                    "activation_code",
                    normalized,
                    "{\"period\":\"" + normalized + "\",\"count\":" + codes.size() + "}");
        } catch (Exception ignore) {
            // keep export available even if audit write fails
        }

        String withBom = "\uFEFF" + sb;
        return withBom.getBytes(StandardCharsets.UTF_8);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteUnusedCode(Long codeId, Long operatorId, String operatorUsername) {
        ActivationCode code = activationCodeMapper.selectById(codeId);
        if (code == null) {
            throw new BizException(40401, "激活码不存在");
        }
        if (code.getUsed() != null && code.getUsed() == 1) {
            throw new BizException(40001, "已使用激活码不可删除");
        }
        activationCodeMapper.deleteById(codeId);
        writeAudit(operatorId, operatorUsername, "activation_code_delete", "activation_code", String.valueOf(codeId),
                "{\"code\":\"" + code.getCode() + "\"}");
    }

    public List<AdminAuditLogVO> listAuditLogs(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 500));
        return adminAuditLogMapper.selectList(new LambdaQueryWrapper<AdminAuditLog>()
                        .orderByDesc(AdminAuditLog::getId)
                        .last("limit " + safeLimit))
                .stream()
                .map(this::toAuditVO)
                .collect(Collectors.toList());
    }

    private void writeAudit(Long operatorId, String operatorUsername,
            String action, String targetType, String targetId, String detailJson) {
        AdminAuditLog log = new AdminAuditLog();
        log.setOperatorId(operatorId);
        log.setOperatorUsername(operatorUsername);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetailJson(detailJson);
        adminAuditLogMapper.insert(log);
    }

    private String generateUniqueCode() {
        for (int i = 0; i < 20; i++) {
            String code = FIXED_CODE_PREFIX + "-" + randomChunk(4) + "-" + randomChunk(4) + "-" + randomChunk(4);
            Long count = activationCodeMapper.selectCount(new LambdaQueryWrapper<ActivationCode>()
                    .eq(ActivationCode::getCode, code));
            if (count == null || count == 0) {
                return code;
            }
        }
        throw new BizException(50001, "激活码生成失败，请重试");
    }

    private String randomChunk(int length) {
        StringBuilder sb = new StringBuilder(length);
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }

    private String normalizePeriod(String period) {
        if (!StringUtils.hasText(period)) {
            return "ALL";
        }
        String value = period.trim().toUpperCase(Locale.ROOT);
        if ("YEAR".equals(value) || "DAY180".equals(value) || "DAY1".equals(value)
                || "PERMANENT".equals(value) || "ALL".equals(value)) {
            return value;
        }
        throw new BizException(40001, "period 仅支持 ALL/DAY1/DAY180/YEAR/PERMANENT");
    }

    private void applyPeriodFilter(LambdaQueryWrapper<ActivationCode> wrapper, String normalizedPeriod) {
        if ("DAY1".equals(normalizedPeriod)) {
            wrapper.eq(ActivationCode::getValidDays, 1);
            return;
        }
        if ("DAY180".equals(normalizedPeriod)) {
            wrapper.eq(ActivationCode::getValidDays, 180);
            return;
        }
        if ("YEAR".equals(normalizedPeriod)) {
            wrapper.eq(ActivationCode::getValidDays, 365);
            return;
        }
        if ("PERMANENT".equals(normalizedPeriod)) {
            wrapper.and(w -> w.isNull(ActivationCode::getValidDays)
                    .or().le(ActivationCode::getValidDays, 0));
        }
    }

    private String formatValidDaysLabel(Integer validDays) {
        if (validDays == null || validDays <= 0) {
            return "永久";
        }
        if (validDays == 1) {
            return "1天试用";
        }
        if (validDays == 180) {
            return "180天";
        }
        if (validDays == 365) {
            return "一年";
        }
        return validDays + "天";
    }

    private String formatDateTime(LocalDateTime time) {
        if (time == null) {
            return "";
        }
        return time.format(CSV_TIME_FORMATTER);
    }

    private String csvEscape(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    private ActivationCodeVO toCodeVO(ActivationCode code) {
        return toCodeVO(code, null);
    }

    private ActivationCodeVO toCodeVO(ActivationCode code, Teacher usedTeacher) {
        ActivationCodeVO vo = new ActivationCodeVO();
        vo.setId(code.getId());
        vo.setCode(code.getCode());
        vo.setUsed(code.getUsed());
        vo.setValidDays(code.getValidDays());
        vo.setUsedBy(code.getUsedBy());
        if (usedTeacher != null) {
            vo.setUsedByUsername(usedTeacher.getUsername());
            vo.setUsedByNickname(usedTeacher.getNickname());
        }
        vo.setUsedAt(code.getUsedAt());
        vo.setCreatedAt(code.getCreatedAt());
        return vo;
    }

    private AdminAuditLogVO toAuditVO(AdminAuditLog log) {
        AdminAuditLogVO vo = new AdminAuditLogVO();
        vo.setId(log.getId());
        vo.setOperatorId(log.getOperatorId());
        vo.setOperatorUsername(log.getOperatorUsername());
        vo.setAction(log.getAction());
        vo.setTargetType(log.getTargetType());
        vo.setTargetId(log.getTargetId());
        vo.setDetailJson(log.getDetailJson());
        vo.setCreatedAt(log.getCreatedAt());
        return vo;
    }
}

package com.classpets.admin.mapper;

import com.classpets.admin.entity.TeacherLastLogin;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface TeacherDeviceTokenMapper {

    @Select("SELECT teacher_id AS teacherId, MAX(last_login_time) AS lastLoginAt FROM teacher_device_token GROUP BY teacher_id")
    List<TeacherLastLogin> selectTeacherLastLogin();
}

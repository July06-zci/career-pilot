package com.example.career_pilot.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.career_pilot.auth.entity.SysRole;
import com.example.career_pilot.auth.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    @Select("SELECT r.id, r.role_code AS roleCode, r.role_name AS roleName " +
            "FROM sys_user_role ur " +
            "JOIN sys_role r ON ur.role_id = r.id " +
            "WHERE ur.user_id = #{userId}")
    List<SysRole> selectRolesByUserId(Long userId);
}

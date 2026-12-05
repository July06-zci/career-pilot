package com.example.career_pilot.auth.service;

import java.util.List;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.career_pilot.auth.dto.LoginRequest;
import com.example.career_pilot.auth.dto.LoginResponse;
import com.example.career_pilot.auth.dto.RegisterRequest;
import com.example.career_pilot.auth.entity.SysRole;
import com.example.career_pilot.auth.entity.SysUser;
import com.example.career_pilot.auth.entity.SysUserRole;
import com.example.career_pilot.auth.mapper.SysRoleMapper;
import com.example.career_pilot.auth.mapper.SysUserMapper;
import com.example.career_pilot.auth.mapper.SysUserRoleMapper;
import com.example.career_pilot.auth.security.JwtUtil;
import com.example.career_pilot.common.exception.BusinessException;

@Service 
public class AuthService {
  private final SysUserMapper userMapper;
  private final SysRoleMapper roleMapper;
  private final SysUserRoleMapper userRoleMapper;
  private final JwtUtil jwtUtil;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public AuthService(SysUserMapper userMapper, SysRoleMapper roleMapper,
                       SysUserRoleMapper userRoleMapper, JwtUtil jwtUtil) {
    this.userMapper = userMapper;
    this.roleMapper = roleMapper;
    this.userRoleMapper = userRoleMapper;
    this.jwtUtil = jwtUtil;
  }

  @Transactional 
  public Long register(RegisterRequest req) {
    LambdaQueryWrapper<SysUser> exists = new LambdaQueryWrapper<>();
    exists.eq(SysUser::getUsername, req.username());
    if (userMapper.selectCount(exists) > 0) {
      throw new BusinessException("USER_EXISTS", "用户名已被注册");
    }

    SysUser user = new SysUser();
    user.setUsername(req.username());
    user.setPasswordHash(passwordEncoder.encode(req.password()));
    user.setPhone(req.phone());
    user.setEmail(req.email());
    user.setStatus(1);
    userMapper.insert(user);

    String roleCode = req.roleCode() == null ? "CANDIDATE" : req.roleCode();
    LambdaQueryWrapper<SysRole> roleQuery = new LambdaQueryWrapper<>();
    roleQuery.eq(SysRole::getRoleCode, roleCode);
    SysRole role = roleMapper.selectOne(roleQuery);

    if (role == null) {
      throw new BusinessException("ROLE_NOT_FOUND", "指定角色不存在");
    }
    
    SysUserRole userRole = new SysUserRole();
    userRole.setUserId(user.getId());
    userRole.setRoleId(role.getId());
    userRoleMapper.insert(userRole);

    return user.getId();
  }

  public LoginResponse login(LoginRequest req) {
    LambdaQueryWrapper<SysUser> query = new LambdaQueryWrapper<>();
    query.eq(SysUser::getUsername, req.username());
    SysUser user = userMapper.selectOne(query);
    if (user == null || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
      throw new BusinessException("LOGIN_FAILED", "用户名或密码错误");
    }

    if (user.getStatus() == 0) {
      throw new  BusinessException("USER_DISABLED", "账号已被禁用");
    }

    List<SysRole> roles = userRoleMapper.selectRolesByUserId(user.getId());
    String token = jwtUtil.generateToken(user.getUsername());
    return new LoginResponse(token, user.getUsername(),
                roles.stream().map(SysRole::getRoleCode).toList());   
  }
}

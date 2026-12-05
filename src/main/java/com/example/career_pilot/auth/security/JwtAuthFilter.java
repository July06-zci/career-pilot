package com.example.career_pilot.auth.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.career_pilot.auth.entity.SysRole;
import com.example.career_pilot.auth.entity.SysUser;
import com.example.career_pilot.auth.mapper.SysUserMapper;
import com.example.career_pilot.auth.mapper.SysUserRoleMapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component 
public class JwtAuthFilter extends OncePerRequestFilter{
  private final JwtUtil jwtUtil;
  private final SysUserMapper userMapper;
  private final SysUserRoleMapper userRoleMapper;

  public JwtAuthFilter(JwtUtil jwtUtil, SysUserMapper userMapper, SysUserRoleMapper userRoleMapper) {
    this.jwtUtil = jwtUtil;
    this.userMapper = userMapper;
    this.userRoleMapper = userRoleMapper;
  }

  @Override 
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
    String header = request.getHeader("Authorization");

    if (header != null && header.startsWith("Bearer ")) {
      String token = header.substring(7);
      try {
        String username = jwtUtil.parseUsername(token);
        LambdaQueryWrapper<SysUser> query = new LambdaQueryWrapper<>();
        query.eq(SysUser::getUsername, username);
        SysUser user = userMapper.selectOne(query);

        if (user != null && user.getStatus() == 1) {
          List<SysRole> roles = userRoleMapper.selectRolesByUserId(user.getId());
          List<SimpleGrantedAuthority> authorities = roles.stream()
            .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getRoleCode()))
            .toList();
          
          var auth  = new  UsernamePasswordAuthenticationToken(user, null, authorities);
          SecurityContextHolder.getContext().setAuthentication(auth);
        }
      } catch (Exception e) {
        SecurityContextHolder.clearContext();
      }
    }
    chain.doFilter(request, response);
  }
}

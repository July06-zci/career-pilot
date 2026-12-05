package com.example.career_pilot.auth.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.career_pilot.auth.dto.LoginRequest;
import com.example.career_pilot.auth.dto.LoginResponse;
import com.example.career_pilot.auth.dto.RegisterRequest;
import com.example.career_pilot.auth.service.AuthService;
import com.example.career_pilot.common.api.ApiResponse;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController 
@RequestMapping("/api/auth")
@Tag(name = "01-认证", description = "注册与登录，无需 JWT")
public class AuthController {
  private final AuthService authService;
  
  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/register")
  @Operation(summary = "用户注册", description = "注册求职者(CANDIDATE)或招聘方(RECRUITER)，返回新用户ID")
  public ApiResponse<Long> register(@Valid @RequestBody RegisterRequest req) {
    return ApiResponse.ok(authService.register(req));
  }

  @PostMapping("/login")
  @Operation(summary = "用户登录", description = "登录成功后返回 JWT，后续接口需在请求头携带 Authorization: Bearer <token>")
  public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
    return ApiResponse.ok(authService.login(req));
  }
}

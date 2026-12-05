package com.example.career_pilot.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

  @NotBlank(message = "用户名不能为空")
  @Size(min = 3, max = 64, message = "用户名长度须在3-64之间")
  String username,

  @NotBlank(message = "密码不能为空")
  @Size(min = 6, max = 64, message = "密码长度须在6-64之间")
  String password,

  @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
  String phone,

  @Email(message = "邮箱格式不正确")
  String email,

  @Pattern(regexp = "^(CANDIDATE|RECRUITER)$", message = "角色只能是 CANDIDATE 或 RECRUITER")
  String roleCode
){
}

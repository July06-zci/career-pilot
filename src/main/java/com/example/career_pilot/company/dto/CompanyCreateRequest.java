package com.example.career_pilot.company.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompanyCreateRequest(
  @NotBlank(message = "企业名称不能为空")
  @Size(min = 2, max = 100, message = "企业名称长度须在2-100之间")
  String name
) {

}

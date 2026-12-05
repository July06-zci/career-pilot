package com.example.career_pilot.job.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobCreateRequest(
  

  @NotBlank(message = "岗位标题不能为空")
  @Size(max = 100, message = "岗位标题不能超过100字")
  String title,

  @Size(max = 40) String city,

  @Min(0) @Max(1000000) Integer salaryMin,

  @Min(0) @Max(1000000) Integer salaryMax,

  @Size(max = 40) String experience,

  @Size(max = 2000) String description
) {
  
} 


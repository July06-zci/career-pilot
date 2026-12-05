package com.example.career_pilot.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OptimizeRequest(
  @NotBlank(message = "目标岗位不能为空")
  @Size(max = 100, message = "目标岗位过长")
  String targetJob,

  @NotBlank(message = "经历内容不能为空")
  @Size(max = 4000, message = "经历内容过长")
  String experience
) {

}

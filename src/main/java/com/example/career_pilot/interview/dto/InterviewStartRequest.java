package com.example.career_pilot.interview.dto;

import jakarta.validation.constraints.NotNull;

public record InterviewStartRequest(
  @NotNull (message = "岗位id不能为空")
  Long jobId
) {

}

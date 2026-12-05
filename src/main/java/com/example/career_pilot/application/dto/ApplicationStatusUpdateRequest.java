package com.example.career_pilot.application.dto;

import com.example.career_pilot.application.enums.ApplicationStatus;

import jakarta.validation.constraints.NotNull;

public record ApplicationStatusUpdateRequest(
  @NotNull (message = "目标状态不能为空")
  ApplicationStatus status
) {
}

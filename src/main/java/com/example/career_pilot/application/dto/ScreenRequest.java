package com.example.career_pilot.application.dto;

import jakarta.validation.constraints.NotNull;

public record ScreenRequest(
  @NotNull (message = "投递id不能为空")
  Long applicationId
) {

}

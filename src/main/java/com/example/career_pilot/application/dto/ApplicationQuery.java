package com.example.career_pilot.application.dto;

import com.example.career_pilot.application.enums.ApplicationStatus;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record ApplicationQuery(
  ApplicationStatus status,

  @Min(value = 1, message = "页码最小为1")
  Integer page,

  @Min(value = 1, message = "每页条数最小为1")
  @Max(value = 100,message = "每页条数最大为100")
  Integer size
) {
  public int safePage() { return page == null ? 1 : page; }
  public int safeSize() { return size == null ? 10 : size; }
}


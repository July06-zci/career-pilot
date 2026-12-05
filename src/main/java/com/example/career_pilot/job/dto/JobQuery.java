package com.example.career_pilot.job.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record JobQuery(@Size(max = 60) String keyword,
  @Size(max = 40) String city,
  @Min(1) Integer page,
  @Min(1)@Max(100) Integer size) {
    public int safePage() {
      return page == null ? 1 : page;
    }

    public int safeSize() {
      return size == null ? 10 : size;
    }
  
  
}

package com.example.career_pilot.interview.dto;

import java.time.LocalDateTime;

public record MessageView(
  Long id,
    String role,
    String content,
    LocalDateTime createdAt
) {

}

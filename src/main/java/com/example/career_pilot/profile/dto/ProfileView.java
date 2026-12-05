package com.example.career_pilot.profile.dto;

import java.time.LocalDateTime;

public record ProfileView(
    Long id,
    String skills,
    Integer experienceYears,
    String highlightProject,
    String expectedRole,
    LocalDateTime updatedAt
) {
}

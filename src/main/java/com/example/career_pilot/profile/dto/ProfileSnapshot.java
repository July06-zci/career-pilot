package com.example.career_pilot.profile.dto;

public record ProfileSnapshot(
    String skills,
    Integer experienceYears,
    String highlightProject,
    String expectedRole
) {
}

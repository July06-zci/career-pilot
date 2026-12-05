package com.example.career_pilot.ai.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MatchRequest(
    @NotNull(message = "岗位id不能为空")
    Long jobId,

    @Size(max = 4000, message = "技能经验过长")
    String skills
) {
}

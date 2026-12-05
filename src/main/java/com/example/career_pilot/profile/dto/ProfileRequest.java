package com.example.career_pilot.profile.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
    @NotBlank(message = "技能栈不能为空")
    @Size(max = 4000, message = "技能栈过长")
    String skills,

    @Min(value = 0, message = "年限不能为负")
    @Max(value = 60, message = "年限不合理")
    Integer experienceYears,

    @Size(max = 4000, message = "项目亮点过长")
    String highlightProject,

    @Size(max = 200, message = "期望岗位过长")
    String expectedRole
) {
}

package com.example.career_pilot.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InterviewAnswerRequest(
  @NotNull(message = "面试id不能为空")
  Long interviewId,

  @NotBlank (message = "回答不能为空")
  @Size (max = 4000, message = "回答过长")
  String answer
) {

}

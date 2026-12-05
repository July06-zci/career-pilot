package com.example.career_pilot.ai.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.career_pilot.ai.dto.OptimizeRequest;
import com.example.career_pilot.ai.entity.AiTask;
import com.example.career_pilot.ai.service.AiTaskService;
import com.example.career_pilot.ai.service.ResumeAiService;
import com.example.career_pilot.auth.entity.SysUser;
import com.example.career_pilot.common.api.ApiResponse;

@RestController
@RequestMapping("/api/ai")
public class AiController {

  private final ResumeAiService resumeAiService;
  private final AiTaskService aiTaskService;

  public AiController(ResumeAiService resumeAiService, AiTaskService aiTaskService) {
    this.resumeAiService = resumeAiService;
    this.aiTaskService = aiTaskService;
  }

  @PostMapping("/optimize")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<String> optimize(
      @Validated @RequestBody OptimizeRequest req,
      @AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(resumeAiService.optimize(user.getId(), req));
  }

  @GetMapping("/tasks")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<List<AiTask>> myTasks(
      @AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(aiTaskService.myTasks(user.getId()));
  }
}

package com.example.career_pilot.ai.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.career_pilot.ai.dto.MatchRequest;
import com.example.career_pilot.ai.service.JobMatchService;
import com.example.career_pilot.auth.entity.SysUser;
import com.example.career_pilot.common.api.ApiResponse;

@RestController
@RequestMapping("/api/ai")
public class JobMatchController {

  private final JobMatchService jobMatchService;

  public JobMatchController(JobMatchService jobMatchService) {
    this.jobMatchService = jobMatchService;
  }

  @PostMapping("/match")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<String> match(
      @Validated @RequestBody MatchRequest req,
      @AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(jobMatchService.match(user.getId(), req));
  }
}

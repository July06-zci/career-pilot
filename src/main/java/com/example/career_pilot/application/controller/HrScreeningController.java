package com.example.career_pilot.application.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.career_pilot.application.dto.ScreenRequest;
import com.example.career_pilot.application.service.HrScreeningService;
import com.example.career_pilot.auth.entity.SysUser;
import com.example.career_pilot.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/hr/screening")
@Tag(name = "04-HR智能筛选", description = "可解释双向匹配：基于投递时的画像快照做AI评估")
public class HrScreeningController {

  private final HrScreeningService hrScreeningService;

  public HrScreeningController(HrScreeningService hrScreeningService) {
    this.hrScreeningService = hrScreeningService;
  }

  @PostMapping("/screen")
  @Operation(summary = "AI 评估候选人", description = "仅 RECRUITER。基于投递冻结的画像快照与岗位做匹配，返回含匹配分、分维度证据、差距建议的JSON。与求职者端MATCH共用同一评估引擎，结论口径一致")
  @PreAuthorize("hasRole('RECRUITER')")
  public ApiResponse<String> screen(
      @Validated @RequestBody ScreenRequest req,
      @AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(hrScreeningService.screen(user.getId(), req.applicationId()));
  }
}

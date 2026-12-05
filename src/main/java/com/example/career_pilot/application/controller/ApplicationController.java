package com.example.career_pilot.application.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.career_pilot.application.dto.ApplicationQuery;
import com.example.career_pilot.application.dto.ApplicationStatusUpdateRequest;
import com.example.career_pilot.application.entity.ApplicationHistory;
import com.example.career_pilot.application.entity.JobApplication;
import com.example.career_pilot.application.service.ApplicationService;
import com.example.career_pilot.auth.entity.SysUser;
import com.example.career_pilot.common.api.ApiResponse;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/applications")
@Tag(name = "03-投递", description = "投递状态机：求职者投递/撤回，招聘方筛选/改状态")
public class ApplicationController {
  private final ApplicationService applicationService;

  public ApplicationController(ApplicationService applicationService) {
    this.applicationService = applicationService;
  }

  @PostMapping("/jobs/{jobId}")
  @Operation(summary = "投递岗位", description = "仅 CANDIDATE。投递时自动冻结当前能力画像为快照，防止事后改简历")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<Long> apply(
      @PathVariable Long jobId,
      @RequestParam(value = "resumeVersionId", required = false) Long resumeVersionId,
      @AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(applicationService.apply(jobId, user.getId(),resumeVersionId));
  }

  @GetMapping("/mine")
  @Operation(summary = "我的投递", description = "仅 CANDIDATE，分页查看自己的投递记录")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<Page<JobApplication>> myApplications(
      @AuthenticationPrincipal SysUser user,
      @Validated ApplicationQuery query) {
    return ApiResponse.ok(applicationService.myApplications(user.getId(), query));
  }

  @PostMapping("/{id}/withdraw")
  @Operation(summary = "撤回投递", description = "仅 CANDIDATE，仅 PENDING/VIEWED 状态可撤回")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<Void> withdraw(
      @PathVariable Long id,
      @AuthenticationPrincipal SysUser user) {
    applicationService.withdraw(id, user.getId());
    return ApiResponse.ok(null);
  }

  @GetMapping("/received")
  @Operation(summary = "收到的投递", description = "仅 RECRUITER，分页查看自己企业岗位收到的投递")
  @PreAuthorize("hasRole('RECRUITER')")
  public ApiResponse<Page<JobApplication>> receivedApplications(
      @AuthenticationPrincipal SysUser user,
      @Validated ApplicationQuery query) {
    return ApiResponse.ok(applicationService.receivedApplications(user.getId(), query));
  }

  @PatchMapping("/{id}/status")
  @Operation(summary = "更新投递状态", description = "仅 RECRUITER，按状态机流转（如 PENDING→VIEWED），非法流转返回 INVALID_TRANSITION")
  @PreAuthorize("hasRole('RECRUITER')")
  public ApiResponse<Void> updateStatus(
      @PathVariable Long id,
      @AuthenticationPrincipal SysUser user,
      @Valid @RequestBody ApplicationStatusUpdateRequest req) {
    applicationService.updateStatus(id, req.status(), user.getId());
    return ApiResponse.ok(null);
  }

  @GetMapping("/{id}/history")
  @Operation(summary = "投递历史", description = "查看某次投递的完整状态流转历史（求职者本人或企业负责人可见）")
  public ApiResponse<java.util.List<ApplicationHistory>> history(
      @PathVariable Long id,
      @AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(applicationService.history(id, user.getId()));
  }
}

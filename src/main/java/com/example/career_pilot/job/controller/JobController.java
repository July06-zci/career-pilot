package com.example.career_pilot.job.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.career_pilot.auth.entity.SysUser;
import com.example.career_pilot.common.api.ApiResponse;
import com.example.career_pilot.job.dto.JobCreateRequest;
import com.example.career_pilot.job.dto.JobQuery;
import com.example.career_pilot.job.entity.Job;
import com.example.career_pilot.job.service.JobService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/jobs")
@Tag(name = "02-岗位", description = "岗位浏览与发布（发布/编辑/删除需 RECRUITER）")
public class JobController {
  private final JobService jobService;

  public JobController(JobService jobService) {
    this.jobService = jobService;
  }

  @GetMapping
  @Operation(summary = "岗位列表", description = "分页查询已上架岗位，支持关键词、城市筛选")
  public ApiResponse<Page<Job>> list(@Validated JobQuery query) {
    return ApiResponse.ok(jobService.page(query));
  }

  @GetMapping("/{id}")
  @Operation(summary = "岗位详情", description = "根据ID查询岗位")
  public ApiResponse<Job> getById(@PathVariable Long id) {
    return ApiResponse.ok(jobService.getById(id));
  }

  @PostMapping
  @Operation(summary = "发布岗位", description = "仅 RECRUITER，发布到当前用户所属企业")
  @PreAuthorize("hasRole('RECRUITER')")
  public ApiResponse<Long> create(
    @AuthenticationPrincipal SysUser user,
    @Validated @RequestBody JobCreateRequest req) {
    return ApiResponse.ok(jobService.create(req, user.getId()));
  }
  
  @PutMapping("/{id}")
  @Operation(summary = "编辑岗位", description = "仅 RECRUITER，只能编辑自己企业的岗位")
  @PreAuthorize("hasRole('RECRUITER')")
  public ApiResponse<Void> update(
    @PathVariable Long id,
    @AuthenticationPrincipal SysUser user,
    @Validated @RequestBody JobCreateRequest req) {
    jobService.update(id, req, user.getId());
    return ApiResponse.ok(null);
  }
  
  @DeleteMapping("/{id}")
  @Operation(summary = "删除岗位", description = "仅 RECRUITER，逻辑删除自己企业的岗位")
  @PreAuthorize("hasRole('RECRUITER')")
  public ApiResponse<Void> deleteById(
    @PathVariable Long id,
    @AuthenticationPrincipal SysUser user) {
    jobService.deleteById(id, user.getId());
    return ApiResponse.ok(null);
  }
}

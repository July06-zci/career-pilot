package com.example.career_pilot.resume.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.career_pilot.auth.entity.SysUser;
import com.example.career_pilot.common.api.ApiResponse;
import com.example.career_pilot.resume.dto.DownloadFile;
import com.example.career_pilot.resume.dto.ResumeVersionQuery;
import com.example.career_pilot.resume.entity.Resume;
import com.example.career_pilot.resume.entity.ResumeVersion;
import com.example.career_pilot.resume.service.ResumeService;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {
  private final ResumeService resumeService;

  public ResumeController(ResumeService resumeService) {
    this.resumeService = resumeService;
  }

  @PostMapping("/upload")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<Long> upload(
      @RequestParam("file") MultipartFile file,
      @AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(resumeService.upload(user.getId(), file));
  }

  @GetMapping("/mine")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<Resume> myResume(@AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(resumeService.myResume(user.getId()));
  }

  @GetMapping("/versions")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<Page<ResumeVersion>> versions(
      @AuthenticationPrincipal SysUser user,
      @Validated ResumeVersionQuery query) {
    return ApiResponse.ok(resumeService.versions(user.getId(), query));
  }

  @PostMapping("/versions/{id}/current")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<Void> setCurrent(
      @PathVariable Long id,
      @AuthenticationPrincipal SysUser user) {
    resumeService.setCurrent(user.getId(), id);
    return ApiResponse.ok(null);
  }

  @GetMapping("/versions/{id}/download")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ResponseEntity<Resource> download(
      @PathVariable Long id,
      @AuthenticationPrincipal SysUser user) {
    DownloadFile df = resumeService.download(user.getId(), id);
    String encoded = URLEncoder.encode(df.originalName(), StandardCharsets.UTF_8);
    ContentDisposition cd = ContentDisposition.attachment()
        .filename(encoded, StandardCharsets.UTF_8)
        .build();
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, cd.toString())
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .body(new FileSystemResource(df.path()));
  }
}

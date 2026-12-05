package com.example.career_pilot.interview.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.career_pilot.auth.entity.SysUser;
import com.example.career_pilot.common.api.ApiResponse;
import com.example.career_pilot.interview.dto.InterviewAnswerRequest;
import com.example.career_pilot.interview.dto.InterviewStartRequest;
import com.example.career_pilot.interview.dto.InterviewView;
import com.example.career_pilot.interview.entity.MockInterview;
import com.example.career_pilot.interview.service.MockInterviewService;

@RestController
@RequestMapping("/api/ai/interviews")
public class MockInterviewController {

  private final MockInterviewService mockInterviewService;

  public MockInterviewController(MockInterviewService mockInterviewService) {
    this.mockInterviewService = mockInterviewService;
  }

  @PostMapping("/start")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<InterviewView> start(
      @Validated @RequestBody InterviewStartRequest req,
      @AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(mockInterviewService.start(user.getId(), req.jobId()));
  }

  @PostMapping("/answer")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<InterviewView> answer(
      @Validated @RequestBody InterviewAnswerRequest req,
      @AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(mockInterviewService.answer(user.getId(), req));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<InterviewView> history(
      @PathVariable Long id,
      @AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(mockInterviewService.history(user.getId(), id));
  }

  @GetMapping("/mine")
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<List<MockInterview>> myInterviews(
      @AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(mockInterviewService.myInterviews(user.getId()));
  }
}

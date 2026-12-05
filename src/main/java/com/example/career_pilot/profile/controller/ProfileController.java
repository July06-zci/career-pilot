package com.example.career_pilot.profile.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.career_pilot.auth.entity.SysUser;
import com.example.career_pilot.common.api.ApiResponse;
import com.example.career_pilot.profile.dto.ProfileRequest;
import com.example.career_pilot.profile.dto.ProfileView;
import com.example.career_pilot.profile.service.ProfileService;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

  private final ProfileService profileService;

  public ProfileController(ProfileService profileService) {
    this.profileService = profileService;
  }

  @GetMapping
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<ProfileView> mine(@AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(profileService.getMine(user.getId()));
  }

  @PostMapping
  @PreAuthorize("hasRole('CANDIDATE')")
  public ApiResponse<Void> save(
      @Validated @RequestBody ProfileRequest req,
      @AuthenticationPrincipal SysUser user) {
    profileService.save(user.getId(), req);
    return ApiResponse.ok(null);
  }
}

package com.example.career_pilot.company.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.career_pilot.auth.entity.SysUser;
import com.example.career_pilot.common.api.ApiResponse;
import com.example.career_pilot.company.dto.CompanyCreateRequest;
import com.example.career_pilot.company.entity.Company;
import com.example.career_pilot.company.service.CompanyService;

import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/companies")
public class CompanyController {
  private final CompanyService companyService;

  public CompanyController(CompanyService companyService) {
    this.companyService = companyService;
  }

  @PostMapping 
  @PreAuthorize("hasRole('RECRUITER')")
  public ApiResponse<Long> create(
    @AuthenticationPrincipal SysUser user,
    @Valid @RequestBody CompanyCreateRequest req) {
      return ApiResponse.ok(companyService.create(req, user.getId()));
    }
  
  @GetMapping("/mine")
  @PreAuthorize("hasRole('RECRUITER')")
  public ApiResponse<Company> mine(@AuthenticationPrincipal SysUser user) {
    return ApiResponse.ok(companyService.getByOwnerUserId(user.getId()));
  }

  @GetMapping("/{id}")
  public ApiResponse<Company> getById(@PathVariable Long id) {
    return ApiResponse.ok(companyService.getById(id));
  }
}

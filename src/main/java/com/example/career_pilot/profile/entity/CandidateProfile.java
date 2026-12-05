package com.example.career_pilot.profile.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName ("candidate_profile")
public class CandidateProfile {
  @TableId (type = IdType.AUTO)
  private Long id;

  private Long userId;
  private String skills;
  private Integer experienceYears;
  private String highlightProject;
  private String expectedRole;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public String getSkills() { return skills; }
  public void setSkills(String skills) { this.skills = skills; }
  public Integer getExperienceYears() { return experienceYears; }
  public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }
  public String getHighlightProject() { return highlightProject; }
  public void setHighlightProject(String highlightProject) { this.highlightProject = highlightProject; }
  public String getExpectedRole() { return expectedRole; }
  public void setExpectedRole(String expectedRole) { this.expectedRole = expectedRole; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

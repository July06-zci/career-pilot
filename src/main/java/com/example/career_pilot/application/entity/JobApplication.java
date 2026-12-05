package com.example.career_pilot.application.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.career_pilot.application.enums.ApplicationStatus;

@TableName("job_application")
public class JobApplication {

  @TableId(type = IdType.AUTO)
  private Long id;

  private Long candidateId;
  private Long jobId;
  private Long resumeVersionId;
  private ApplicationStatus status;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private String profileSnapshot;


  @TableLogic
  private Integer deleted;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getCandidateId() { return candidateId; }
  public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }
  public Long getJobId() { return jobId; }
  public void setJobId(Long jobId) { this.jobId = jobId; }
  public Long getResumeVersionId() { return resumeVersionId; }
  public void setResumeVersionId(Long resumeVersionId) { this.resumeVersionId = resumeVersionId; }
  public ApplicationStatus getStatus() { return status; }
  public void setStatus(ApplicationStatus status) { this.status = status; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
  public Integer getDeleted() { return deleted; }
  public void setDeleted(Integer deleted) { this.deleted = deleted; }
  public String getProfileSnapshot() { return profileSnapshot; }
  public void setProfileSnapshot(String profileSnapshot) { this.profileSnapshot = profileSnapshot; }

}

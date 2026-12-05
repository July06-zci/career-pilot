package com.example.career_pilot.resume.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("resume")
public class Resume {

  @TableId(type = IdType.AUTO)
  private Long id;

  private Long candidateId;
  private Long fileId;
  private Integer currentVersion;
  private String parseStatus;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getCandidateId() { return candidateId; }
  public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }
  public Long getFileId() { return fileId; }
  public void setFileId(Long fileId) { this.fileId = fileId; }
  public Integer getCurrentVersion() { return currentVersion; }
  public void setCurrentVersion(Integer currentVersion) { this.currentVersion = currentVersion; }
  public String getParseStatus() { return parseStatus; }
  public void setParseStatus(String parseStatus) { this.parseStatus = parseStatus; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

package com.example.career_pilot.resume.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("resume_version")
public class ResumeVersion {
  
  @TableId(type = IdType.AUTO)
  private Long id;

  private Long resumeId;
  private Integer versionNo;
  private Long fileId;
  private String source;
  private String contentJson;
  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getResumeId() { return resumeId; }
  public void setResumeId(Long resumeId) { this.resumeId = resumeId; }
  public Integer getVersionNo() { return versionNo; }
  public void setVersionNo(Integer versionNo) { this.versionNo = versionNo; }
  public Long getFileId() { return fileId; }
  public void setFileId(Long fileId) { this.fileId = fileId; }
  public String getSource() { return source; }
  public void setSource(String source) { this.source = source; }
  public String getContentJson() { return contentJson; }
  public void setContentJson(String contentJson) { this.contentJson = contentJson; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

package com.example.career_pilot.application.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.career_pilot.application.enums.ApplicationStatus;

@TableName("application_history")
public class ApplicationHistory {

  @TableId(type = IdType.AUTO)
  private Long id;

  private Long applicationId;
  private ApplicationStatus fromStatus;
  private ApplicationStatus toStatus;
  private Long operatorId;
  private LocalDateTime createdAt;
  
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getApplicationId() { return applicationId; }
  public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }
  public ApplicationStatus getFromStatus() { return fromStatus; }
  public void setFromStatus(ApplicationStatus fromStatus) { this.fromStatus = fromStatus; }
  public ApplicationStatus getToStatus() { return toStatus; }
  public void setToStatus(ApplicationStatus toStatus) { this.toStatus = toStatus; }
  public Long getOperatorId() { return operatorId; }
  public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

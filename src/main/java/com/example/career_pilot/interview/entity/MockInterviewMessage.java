package com.example.career_pilot.interview.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("mock_interview_message")
public class MockInterviewMessage {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long interviewId;
  private String role;
  private String content;
  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getInterviewId() { return interviewId; }
  public void setInterviewId(Long interviewId) { this.interviewId = interviewId; }
  public String getRole() { return role; }
  public void setRole(String role) { this.role = role; }
  public String getContent() { return content; }
  public void setContent(String content) { this.content = content; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

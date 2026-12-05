package com.example.career_pilot.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.career_pilot.application.entity.ApplicationHistory;
import com.example.career_pilot.application.entity.JobApplication;
import com.example.career_pilot.application.enums.ApplicationStatus;
import com.example.career_pilot.application.mapper.ApplicationHistoryMapper;
import com.example.career_pilot.application.mapper.JobApplicationMapper;
import com.example.career_pilot.common.exception.BusinessException;
import com.example.career_pilot.company.api.CompanyApi;
import com.example.career_pilot.job.api.JobApi;
import com.example.career_pilot.profile.api.ProfileApi;
import com.example.career_pilot.resume.api.ResumeApi;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

  @Mock JobApplicationMapper applicationMapper;
  @Mock ApplicationHistoryMapper historyMapper;
  @Mock JobApi jobApi;
  @Mock CompanyApi companyApi;
  @Mock ResumeApi resumeApi;
  @Mock ProfileApi profileApi;

  ApplicationService service;

  @BeforeEach
  void setUp() {
    service = new ApplicationService(applicationMapper, historyMapper,
        jobApi, companyApi, resumeApi, profileApi);
  }

  private JobApplication app(ApplicationStatus status) {
    JobApplication a = new JobApplication();
    a.setId(100L);
    a.setJobId(1L);
    a.setCandidateId(10L);
    a.setStatus(status);
    return a;
  }

  private void mockOwner(Long ownerId) {
    when(jobApi.isOwnedBy(1L, ownerId)).thenReturn(true);
  }

  @Test
  @DisplayName("合法流转：PENDING -> VIEWED 应成功并写历史")
  void legalTransition() {
    mockOwner(99L);
    when(applicationMapper.selectById(100L)).thenReturn(app(ApplicationStatus.PENDING));

    service.updateStatus(100L, ApplicationStatus.VIEWED, 99L);

    ArgumentCaptor<JobApplication> captor = ArgumentCaptor.forClass(JobApplication.class);
    verify(applicationMapper).updateById(captor.capture());
    assertEquals(ApplicationStatus.VIEWED, captor.getValue().getStatus());
    verify(historyMapper).insert(any(ApplicationHistory.class));
  }

  @Test
  @DisplayName("非法流转：PENDING -> INTERVIEW 应被拒绝")
  void illegalTransition() {
    mockOwner(99L);
    when(applicationMapper.selectById(100L)).thenReturn(app(ApplicationStatus.PENDING));

    BusinessException ex = assertThrows(BusinessException.class,
        () -> service.updateStatus(100L, ApplicationStatus.INTERVIEW, 99L));

    assertEquals("INVALID_TRANSITION", ex.getCode());
    verify(applicationMapper, never()).updateById(any(JobApplication.class));
  }

  @Test
  @DisplayName("越权：非企业所有者不能改投递状态")
  void forbiddenOwner() {
    when(jobApi.isOwnedBy(1L, 888L)).thenReturn(false);
    when(applicationMapper.selectById(100L)).thenReturn(app(ApplicationStatus.PENDING));

    BusinessException ex = assertThrows(BusinessException.class,
        () -> service.updateStatus(100L, ApplicationStatus.VIEWED, 888L));

    assertEquals("FORBIDDEN", ex.getCode());
    verify(applicationMapper, never()).updateById(any(JobApplication.class));
  }
}

package com.example.career_pilot.application.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.career_pilot.application.dto.ApplicationQuery;
import com.example.career_pilot.application.entity.ApplicationHistory;
import com.example.career_pilot.application.entity.JobApplication;
import com.example.career_pilot.application.enums.ApplicationStatus;
import com.example.career_pilot.application.mapper.ApplicationHistoryMapper;
import com.example.career_pilot.application.mapper.JobApplicationMapper;
import com.example.career_pilot.common.exception.BusinessException;
import com.example.career_pilot.company.api.CompanyApi;
import com.example.career_pilot.job.api.JobApi;
import com.example.career_pilot.resume.api.ResumeApi;
import com.example.career_pilot.profile.api.ProfileApi;
import com.example.career_pilot.profile.dto.ProfileSnapshot;
import com.example.career_pilot.profile.util.ProfileJson;


@Service
public class ApplicationService {
  private final JobApplicationMapper applicationMapper;
  private final ApplicationHistoryMapper historyMapper;
  private final JobApi jobApi;
  private final CompanyApi companyApi;
  private final ResumeApi resumeApi;
  private final ProfileApi profileApi;

  // 状态流转规则表：key=当前状态，value=允许流转到的状态集合
  private static final Map<ApplicationStatus, Set<ApplicationStatus>> TRANSITIONS = Map.of(
      ApplicationStatus.PENDING, Set.of(ApplicationStatus.VIEWED, ApplicationStatus.REJECTED, ApplicationStatus.WITHDRAWN),
      ApplicationStatus.VIEWED, Set.of(ApplicationStatus.SCREENING, ApplicationStatus.REJECTED),
      ApplicationStatus.SCREENING, Set.of(ApplicationStatus.INTERVIEW, ApplicationStatus.REJECTED),
      ApplicationStatus.INTERVIEW, Set.of(ApplicationStatus.OFFERED, ApplicationStatus.REJECTED),
      ApplicationStatus.OFFERED, Set.of(),
      ApplicationStatus.REJECTED, Set.of(),
      ApplicationStatus.WITHDRAWN, Set.of()
  );

  public ApplicationService(JobApplicationMapper applicationMapper,
      ApplicationHistoryMapper historyMapper, JobApi jobApi,
      CompanyApi companyApi, ResumeApi resumeApi, ProfileApi profileApi) {
    this.applicationMapper = applicationMapper;
    this.historyMapper = historyMapper;
    this.jobApi = jobApi;
    this.companyApi = companyApi;
    this.resumeApi = resumeApi;
    this.profileApi = profileApi;
  }


  @Transactional
  public Long apply(Long jobId, Long candidateId, Long resumeVersionId) {
    if (!jobApi.isAvailable(jobId)) {
      throw new BusinessException("JOB_NOT_FOUND", "岗位不存在或已下架");
    }

    LambdaQueryWrapper<JobApplication> query = new LambdaQueryWrapper<>();
    query.eq(JobApplication::getCandidateId, candidateId)
         .eq(JobApplication::getJobId, jobId);
    if (applicationMapper.selectCount(query) > 0) {
      throw new BusinessException("ALREADY_APPLIED", "请勿重复投递同一岗位");
    }

    if (!resumeApi.isVersionOwnedBy(resumeVersionId, candidateId)) {
      throw new BusinessException("FORBIDDEN", "只能使用自己的简历版本投递");
    }

    JobApplication app = new JobApplication();
    app.setCandidateId(candidateId);
    app.setJobId(jobId);
    app.setResumeVersionId(resumeVersionId);
    ProfileSnapshot snapshot = profileApi.getSnapshotOrNull(candidateId);
    app.setProfileSnapshot(ProfileJson.toJsonSnapshot(snapshot));
    app.setStatus(ApplicationStatus.PENDING);
    applicationMapper.insert(app);

    writeHistory(app.getId(), null, ApplicationStatus.PENDING, candidateId);
    return app.getId();
  }

  @Transactional
  public void updateStatus(Long id, ApplicationStatus newStatus, Long operatorId) {
    JobApplication app = getById(id);
    assertJobOwner(app.getJobId(), operatorId);

    ApplicationStatus current = app.getStatus();
    Set<ApplicationStatus> allowed = TRANSITIONS.get(current);
    if (allowed == null || !allowed.contains(newStatus)) {
      throw new BusinessException("INVALID_TRANSITION", "不允许的状态流转");
    }

    ApplicationStatus old = app.getStatus();
    app.setStatus(newStatus);
    applicationMapper.updateById(app);
    writeHistory(id, old, newStatus, operatorId);
  }

  @Transactional
  public void withdraw(Long id, Long candidateId) {
    JobApplication app = getById(id);
    if (!app.getCandidateId().equals(candidateId)) {
      throw new BusinessException("FORBIDDEN", "只能撤回自己的投递");
    }
    ApplicationStatus old = app.getStatus();
    if (old != ApplicationStatus.PENDING && old != ApplicationStatus.VIEWED) {
      throw new BusinessException("INVALID_TRANSITION", "当前状态不可撤回");
    }
    app.setStatus(ApplicationStatus.WITHDRAWN);
    applicationMapper.updateById(app);
    writeHistory(id, old, ApplicationStatus.WITHDRAWN, candidateId);
  }

  public Page<JobApplication> myApplications(Long candidateId, ApplicationQuery query) {
    Page<JobApplication> page = new Page<>(query.safePage(), query.safeSize());
    LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(JobApplication::getCandidateId, candidateId);
    if (query.status() != null) {
      wrapper.eq(JobApplication::getStatus, query.status());
    }
    wrapper.orderByDesc(JobApplication::getCreatedAt);
    return applicationMapper.selectPage(page, wrapper);
  }

  public Page<JobApplication> receivedApplications(Long ownerUserId, ApplicationQuery query) {
    Long companyId = companyApi.getByOwnerUserId(ownerUserId).getId();
    List<Long> jobIds = jobApi.listIdsByCompanyId(companyId);
    Page<JobApplication> page = new Page<>(query.safePage(), query.safeSize());
    if (jobIds.isEmpty()) {
      return page;
    }
    LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
    wrapper.in(JobApplication::getJobId, jobIds);
    if (query.status() != null) {
      wrapper.eq(JobApplication::getStatus, query.status());
    }
    wrapper.orderByDesc(JobApplication::getCreatedAt);
    return applicationMapper.selectPage(page, wrapper);
  }

  public List<ApplicationHistory> history(Long id, Long operatorId) {
    JobApplication app = getById(id);
    boolean isCandidate = app.getCandidateId().equals(operatorId);
    boolean isOwner = jobApi.isOwnedBy(app.getJobId(), operatorId);
    if (!isCandidate && !isOwner) {
      throw new BusinessException("FORBIDDEN", "无权查看该投递历史");
    }
    LambdaQueryWrapper<ApplicationHistory> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(ApplicationHistory::getApplicationId, id)
           .orderByAsc(ApplicationHistory::getCreatedAt);
    return historyMapper.selectList(wrapper);
  }

  public JobApplication getById(Long id) {
    JobApplication app = applicationMapper.selectById(id);
    if (app == null) {
      throw new BusinessException("APPLICATION_NOT_FOUND", "投递记录不存在");
    }
    return app;
  }

  private void assertJobOwner(Long jobId, Long ownerUserId) {
    if (!jobApi.isOwnedBy(jobId, ownerUserId)) {
      throw new BusinessException("FORBIDDEN", "只能处理自己企业岗位的投递");
    }
  }

  private void writeHistory(Long applicationId, ApplicationStatus from,
      ApplicationStatus to, Long operatorId) {
    ApplicationHistory history = new ApplicationHistory();
    history.setApplicationId(applicationId);
    history.setFromStatus(from);
    history.setToStatus(to);
    history.setOperatorId(operatorId);
    historyMapper.insert(history);
  }

}

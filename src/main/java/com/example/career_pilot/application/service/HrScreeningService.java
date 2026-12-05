package com.example.career_pilot.application.service;

import org.springframework.stereotype.Service;

import com.example.career_pilot.ai.service.MatchEngine;
import com.example.career_pilot.application.entity.JobApplication;
import com.example.career_pilot.application.mapper.JobApplicationMapper;
import com.example.career_pilot.common.exception.BusinessException;
import com.example.career_pilot.company.entity.Company;
import com.example.career_pilot.company.service.CompanyService;
import com.example.career_pilot.job.entity.Job;
import com.example.career_pilot.job.mapper.JobMapper;
import com.example.career_pilot.profile.dto.ProfileSnapshot;
import com.example.career_pilot.profile.util.ProfileJson;

@Service 
public class HrScreeningService {

  private final JobApplicationMapper applicationMapper;
  private final JobMapper jobMapper;
  private final CompanyService companyService;
  private final MatchEngine matchEngine;

  public HrScreeningService(JobApplicationMapper applicationMapper,
    JobMapper jobMapper, CompanyService companyService, MatchEngine matchEngine) {
    this.applicationMapper = applicationMapper;
    this.jobMapper = jobMapper;
    this.companyService = companyService;
    this.matchEngine = matchEngine;
  }

  public String screen(Long hrUserId, Long applicationId) {
    JobApplication app = applicationMapper.selectById(applicationId);
    if (app == null) {
      throw new BusinessException("APPLICATION_NOT_FOUND", "投递记录不存在");
    }

    Job job = jobMapper.selectById(app.getJobId());
    if (job == null) {
      throw new BusinessException("JOB_NOT_FOUND", "岗位不存在");
    }
    assertJobOwner(job, hrUserId);

    ProfileSnapshot snapshot = ProfileJson.fromJson(app.getProfileSnapshot());
    if (snapshot == null) {
      throw new BusinessException("PROFILE_NOT_FOUND", "该候选人投递时未填写能力画像");
    }

    return matchEngine.evaluate(hrUserId, job, snapshot, "SCREEN");
  }

  private void assertJobOwner(Job job, Long hrUserId) {
    Company company = companyService.getById(job.getCompanyId());
    if (company == null || !company.getOwnerUserId().equals(hrUserId)) {
      throw new BusinessException("FORBIDDEN", "只能筛选自己企业岗位的投递");
    }
  }
}

package com.example.career_pilot.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.career_pilot.application.entity.ApplicationHistory;
import com.example.career_pilot.application.entity.JobApplication;
import com.example.career_pilot.application.enums.ApplicationStatus;
import com.example.career_pilot.application.mapper.ApplicationHistoryMapper;
import com.example.career_pilot.application.mapper.JobApplicationMapper;
import com.example.career_pilot.application.service.ApplicationService;
import com.example.career_pilot.auth.entity.SysUser;
import com.example.career_pilot.auth.mapper.SysUserMapper;
import com.example.career_pilot.common.exception.BusinessException;
import com.example.career_pilot.company.entity.Company;
import com.example.career_pilot.company.mapper.CompanyMapper;
import com.example.career_pilot.job.entity.Job;
import com.example.career_pilot.job.mapper.JobMapper;
import com.example.career_pilot.profile.entity.CandidateProfile;
import com.example.career_pilot.profile.mapper.CandidateProfileMapper;
import com.example.career_pilot.profile.util.ProfileJson;

@SpringBootTest 
@Transactional 
class ApplicationFlowIntegrationTest {

  @Autowired ApplicationService applicationService;
  @Autowired SysUserMapper userMapper;
  @Autowired CompanyMapper companyMapper;
  @Autowired JobMapper jobMapper;
  @Autowired CandidateProfileMapper profileMapper;
  @Autowired JobApplicationMapper applicationMapper;
  @Autowired ApplicationHistoryMapper historyMapper;

  private SysUser createUser(String username) {
    SysUser u = new SysUser();
    u.setUsername(username);
    u.setPasswordHash("test-hash");
    u.setStatus(1);
    userMapper.insert(u);
    return u;
  }

  private Job createJob(Long companyId, String title) {
    Job j = new Job();
    j.setCompanyId(companyId);
    j.setTitle(title);
    j.setCity("深圳");
    j.setStatus(1);
    jobMapper.insert(j);
    return j;
  }

  @Test 
  @DisplayName("完整闭环：投递冻结快照 -> 状态流转 -> 历史留痕")
  void fullApplicationFlow() {
    SysUser hr = createUser("it_hr_flow");
    SysUser candidate = createUser("it_candidate_flow");

    Company company = new Company();
    company.setOwnerUserId(hr.getId());
    company.setName("测试企业");
    company.setStatus(0);
    companyMapper.insert(company);

    Job job = createJob(company.getId(), "Java后端");

    CandidateProfile profile = new CandidateProfile();
    profile.setUserId(candidate.getId());
    profile.setSkills("Java,Spring Boot");
    profile.setExperienceYears(3);
    profile.setHighlightProject("AI招聘平台");
    profile.setExpectedRole("Java后端");
    profileMapper.insert(profile);

    Long appId = applicationService.apply(job.getId(), candidate.getId(), null);

    JobApplication saved = applicationMapper.selectById(appId);
    assertNotNull(saved);
    assertEquals(ApplicationStatus.PENDING, saved.getStatus());
    assertNotNull(saved.getProfileSnapshot());
    assertEquals("Java,Spring Boot", ProfileJson.fromJson(saved.getProfileSnapshot()).skills());

    applicationService.updateStatus(appId, ApplicationStatus.VIEWED, hr.getId());

    assertEquals(ApplicationStatus.VIEWED, applicationMapper.selectById(appId).getStatus());

    LambdaQueryWrapper<ApplicationHistory> w = new LambdaQueryWrapper<>();
    w.eq(ApplicationHistory::getApplicationId, appId)
     .orderByAsc(ApplicationHistory::getCreatedAt);
    List<ApplicationHistory> history = historyMapper.selectList(w);
    assertEquals(2, history.size());
    assertEquals(ApplicationStatus.PENDING, history.get(0).getToStatus());
    assertEquals(ApplicationStatus.VIEWED, history.get(1).getToStatus());

  }

   @Test
  @DisplayName("快照冻结：投递后改画像，投递里的快照不变")
  void snapshotFrozen() {
    SysUser hr = createUser("it_hr_snap");
    SysUser candidate = createUser("it_candidate_snap");

    Company company = new Company();
    company.setOwnerUserId(hr.getId());
    company.setName("测试企业2");
    company.setStatus(0);
    companyMapper.insert(company);

    Job job = createJob(company.getId(), "前端工程师");

    CandidateProfile profile = new CandidateProfile();
    profile.setUserId(candidate.getId());
    profile.setSkills("Vue3");
    profile.setExperienceYears(2);
    profileMapper.insert(profile);

    Long appId = applicationService.apply(job.getId(), candidate.getId(), null);

    // 投递后把画像改成 React
    profile.setSkills("React");
    profileMapper.updateById(profile);

    // 投递里的快照应仍是 Vue3
    JobApplication saved = applicationMapper.selectById(appId);
    assertEquals("Vue3", ProfileJson.fromJson(saved.getProfileSnapshot()).skills());
  }

  @Test
  @DisplayName("重复投递同一岗位应被拒绝")
  void duplicateApplicationRejected() {
    SysUser hr = createUser("it_hr_dup");
    SysUser candidate = createUser("it_candidate_dup");

    Company company = new Company();
    company.setOwnerUserId(hr.getId());
    company.setName("测试企业3");
    company.setStatus(0);
    companyMapper.insert(company);

    Job job = createJob(company.getId(), "测试岗位");

    applicationService.apply(job.getId(), candidate.getId(), null);

    BusinessException ex = assertThrows(BusinessException.class,
        () -> applicationService.apply(job.getId(), candidate.getId(), null));
    assertEquals("ALREADY_APPLIED", ex.getCode());
  }


}
package com.example.career_pilot.job.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.career_pilot.common.exception.BusinessException;
import com.example.career_pilot.company.entity.Company;
import com.example.career_pilot.company.service.CompanyService;
import com.example.career_pilot.job.api.JobApi;
import com.example.career_pilot.job.dto.JobCreateRequest;
import com.example.career_pilot.job.dto.JobQuery;
import com.example.career_pilot.job.entity.Job;
import com.example.career_pilot.job.mapper.JobMapper;

@Service 
public class JobService implements JobApi {
  private final JobMapper jobMapper;
  private final CompanyService companyService;

  public JobService(JobMapper jobMapper, CompanyService companyService) {
    this.jobMapper = jobMapper;
    this.companyService = companyService;
  }

  public Page<Job> page(JobQuery query) {
    Page<Job> page = new Page<>(query.safePage(), query.safeSize());
    
    LambdaQueryWrapper<Job> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(Job::getStatus, 1);
    if (StringUtils.hasText(query.keyword())) {
      wrapper.like(Job::getTitle, query.keyword());
    }

    if (StringUtils.hasText(query.city())) {
      wrapper.eq(Job::getCity, query.city());
    }

    return jobMapper.selectPage(page, wrapper);
  }

  public Job getById(Long id) {
    Job job = jobMapper.selectById(id);
    if (job == null) {
      throw new BusinessException("JOB_NOT_FOUND", "岗位不存在或已下架");
    }
    return job;
  }

  @Transactional 
  public Long create(JobCreateRequest req, Long ownerUserId) {
    Company company = companyService.getByOwnerUserId(ownerUserId);
    Job job = new Job();
    job.setCompanyId(company.getId());
    job.setTitle(req.title());
    job.setCity(req.city());
    job.setSalaryMin(req.salaryMin());
    job.setSalaryMax(req.salaryMax());
    job.setExperience(req.experience());
    job.setDescription(req.description());
    job.setStatus(1);
    jobMapper.insert(job);
    return job.getId();
  }

  @Transactional
  public void update(Long id, JobCreateRequest req, Long ownerUserId) {
    assertOwnership(id, ownerUserId);
    Job job = new Job();
    job.setId(id);
    job.setTitle(req.title());
    job.setCity(req.city());
    job.setSalaryMin(req.salaryMin());
    job.setSalaryMax(req.salaryMax());
    job.setExperience(req.experience());
    job.setDescription(req.description());
    jobMapper.updateById(job);
  }

  @Transactional 
  public void deleteById(Long id, Long ownerUserId) {
    assertOwnership(id, ownerUserId);
    jobMapper.deleteById(id);
  }

  private void assertOwnership(Long jobId, Long ownerUserId) {
    Job job = getById(jobId);
    Company company = companyService.getById(job.getCompanyId());
    if (!company.getOwnerUserId().equals(ownerUserId)) {
      throw new BusinessException("FORBIDDEN", "只能操作自己企业的岗位");
    }
  }

  // ===== 以下为 JobApi 契约实现（供其他域调用） =====

  @Override
  public boolean isAvailable(Long jobId) {
    Job job = jobMapper.selectById(jobId);
    return job != null && job.getStatus() != null && job.getStatus() == 1;
  }

  @Override
  public List<Long> listIdsByCompanyId(Long companyId) {
    return jobMapper.selectList(
        new LambdaQueryWrapper<Job>().eq(Job::getCompanyId, companyId))
        .stream().map(Job::getId).toList();
  }

  @Override
  public boolean isOwnedBy(Long jobId, Long ownerUserId) {
    Job job = jobMapper.selectById(jobId);
    if (job == null) {
      return false;
    }
    Company company = companyService.getById(job.getCompanyId());
    return company.getOwnerUserId().equals(ownerUserId);
  }

}

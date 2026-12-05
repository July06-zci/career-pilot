package com.example.career_pilot.ai.service;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.career_pilot.ai.dto.MatchRequest;
import com.example.career_pilot.common.exception.BusinessException;
import com.example.career_pilot.job.entity.Job;
import com.example.career_pilot.job.mapper.JobMapper;
import com.example.career_pilot.profile.dto.ProfileSnapshot;
import com.example.career_pilot.profile.service.ProfileService;

@Service 
public class JobMatchService {

  private final JobMapper jobMapper;
  private final ProfileService profileService;
  private final MatchEngine matchEngine;

  public JobMatchService(JobMapper jobMapper, ProfileService profileService,
      MatchEngine matchEngine) {
    this.jobMapper = jobMapper;
    this.profileService = profileService;
    this.matchEngine = matchEngine;
  }

 public String match(Long userId, MatchRequest req) {
    LambdaQueryWrapper<Job> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(Job::getId, req.jobId()).eq(Job::getStatus, 1);
    Job job = jobMapper.selectOne(wrapper);
    if (job == null) {
      throw new BusinessException("JOB_NOT_FOUND", "岗位不存在或已下架");
    }

    ProfileSnapshot profile = profileService.requireSnapshot(userId);
    return matchEngine.evaluate(userId, job, profile, "MATCH");
  }
}
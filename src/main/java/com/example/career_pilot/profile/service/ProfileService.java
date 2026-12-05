package com.example.career_pilot.profile.service;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.career_pilot.common.exception.BusinessException;
import com.example.career_pilot.profile.api.ProfileApi;
import com.example.career_pilot.profile.dto.ProfileRequest;
import com.example.career_pilot.profile.dto.ProfileSnapshot;
import com.example.career_pilot.profile.dto.ProfileView;
import com.example.career_pilot.profile.entity.CandidateProfile;
import com.example.career_pilot.profile.mapper.CandidateProfileMapper;

@Service
public class ProfileService implements ProfileApi {

  private final CandidateProfileMapper mapper;

  public ProfileService(CandidateProfileMapper mapper) {
    this.mapper = mapper;
  }

  public ProfileView getMine(Long userId) {
    CandidateProfile p = getProfileOrNull(userId);
    if (p == null) {
      return null;
    }
    return new ProfileView(
        p.getId(), p.getSkills(), p.getExperienceYears(),
        p.getHighlightProject(), p.getExpectedRole(), p.getUpdatedAt());
  }

  public ProfileSnapshot requireSnapshot(Long userId) {
    CandidateProfile p = getProfileOrNull(userId);
    if (p == null) {
      throw new BusinessException("PROFILE_NOT_FOUND", "请先填写能力画像");
    }
    return new ProfileSnapshot(
        p.getSkills(), p.getExperienceYears(),
        p.getHighlightProject(), p.getExpectedRole());
  }

  public void save(Long userId, ProfileRequest req) {
    CandidateProfile p = getProfileOrNull(userId);
    if (p == null) {
      p = new CandidateProfile();
      p.setUserId(userId);
    }
    p.setSkills(req.skills());
    p.setExperienceYears(req.experienceYears());
    p.setHighlightProject(req.highlightProject());
    p.setExpectedRole(req.expectedRole());
    if (p.getId() == null) {
      mapper.insert(p);
    } else {
      mapper.updateById(p);
    }
  }

  public CandidateProfile getProfileOrNull(Long userId) {
    LambdaQueryWrapper<CandidateProfile> w = new LambdaQueryWrapper<>();
    w.eq(CandidateProfile::getUserId, userId);
    return mapper.selectOne(w);
  }

  // ===== ProfileApi 契约实现 =====

  @Override
  public ProfileSnapshot getSnapshotOrNull(Long userId) {
    CandidateProfile p = getProfileOrNull(userId);
    if (p == null) {
      return null;
    }
    return new ProfileSnapshot(p.getSkills(), p.getExperienceYears(),
        p.getHighlightProject(), p.getExpectedRole());
  }
}

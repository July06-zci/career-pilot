package com.example.career_pilot.profile.util;

import com.example.career_pilot.profile.dto.ProfileSnapshot;
import com.example.career_pilot.profile.entity.CandidateProfile;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class ProfileJson {
  private static final ObjectMapper MAPPER = new ObjectMapper();

  private ProfileJson() {}

  public static String toJson(CandidateProfile profile) {
    if (profile == null) {
      return null;
    }
    ProfileSnapshot snapshot = new ProfileSnapshot(
        profile.getSkills(),
        profile.getExperienceYears(),
        profile.getHighlightProject(),
        profile.getExpectedRole());
    return toJsonSnapshot(snapshot);
  }

  /** 直接序列化 DTO 快照，供跨服务契约场景使用（不依赖数据库实体） */
  public static String toJsonSnapshot(ProfileSnapshot snapshot) {
    if (snapshot == null) {
      return null;
    }
    try {
      return MAPPER.writeValueAsString(snapshot);
    } catch (JsonProcessingException e) {
      return null;
    }
  }

  public static ProfileSnapshot fromJson(String json) {
    if (json == null || json.isBlank()) {
      return null;
    }
    try {
      return MAPPER.readValue(json, ProfileSnapshot.class);
    } catch (JsonProcessingException e) {
      return null;
    }
  }
}

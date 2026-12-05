package com.example.career_pilot.profile.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.career_pilot.profile.dto.ProfileSnapshot;
import com.example.career_pilot.profile.entity.CandidateProfile;

class ProfileJsonTest {

  private CandidateProfile profile(String skills, Integer years, String project, String role) {
    CandidateProfile p = new CandidateProfile();
    p.setSkills(skills);
    p.setExperienceYears(years);
    p.setHighlightProject(project);
    p.setExpectedRole(role);
    return p;
  }

  @Test
  @DisplayName("null 画像 -> null JSON")
  void toJsonNull() {
    assertNull(ProfileJson.toJson(null));
  }

  @Test
  @DisplayName("实体转 JSON 再还原，四个字段一致")
  void roundTrip() {
    CandidateProfile p = profile("Java, Spring Boot", 3, "做过AI招聘平台", "Java后端");

    String json = ProfileJson.toJson(p);
    assertNotNull(json);

    ProfileSnapshot snapshot = ProfileJson.fromJson(json);
    assertNotNull(snapshot);
    assertEquals("Java, Spring Boot", snapshot.skills());
    assertEquals(3, snapshot.experienceYears());
    assertEquals("做过AI招聘平台", snapshot.highlightProject());
    assertEquals("Java后端", snapshot.expectedRole());
  }

  @Test
  @DisplayName("null / 空白 JSON -> null")
  void fromJsonBlank() {
    assertNull(ProfileJson.fromJson(null));
    assertNull(ProfileJson.fromJson(""));
    assertNull(ProfileJson.fromJson("   "));
  }

  @Test
  @DisplayName("非法 JSON -> null（降级不抛异常）")
  void fromJsonInvalid() {
    assertNull(ProfileJson.fromJson("{坏掉的json"));
  }
}

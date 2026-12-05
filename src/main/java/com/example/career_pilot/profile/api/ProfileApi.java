package com.example.career_pilot.profile.api;

import com.example.career_pilot.profile.dto.ProfileSnapshot;

/**
 * 画像域对外契约。
 * 用 DTO（ProfileSnapshot）而非实体（CandidateProfile）作为返回值，
 * 避免跨服务暴露数据库实体——这是微服务契约设计的重要原则。
 */
public interface ProfileApi {

  /** 获取画像快照；未填写返回 null */
  ProfileSnapshot getSnapshotOrNull(Long userId);
}

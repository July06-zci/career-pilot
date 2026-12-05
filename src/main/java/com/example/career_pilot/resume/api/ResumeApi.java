package com.example.career_pilot.resume.api;

/**
 * 简历域对外契约。
 * 投递时校验简历版本归属，只暴露"能不能用"的判断，不暴露数据表。
 */
public interface ResumeApi {

  /** 简历版本是否存在且属于指定候选人 */
  boolean isVersionOwnedBy(Long versionId, Long candidateId);
}

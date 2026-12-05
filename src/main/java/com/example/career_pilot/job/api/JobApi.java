package com.example.career_pilot.job.api;

import java.util.List;

import com.example.career_pilot.job.entity.Job;

/**
 * 岗位域对外契约。
 * 其他域只能通过这个接口访问岗位，不得直接注入 JobMapper。
 * 将来拆成独立服务时，本接口可直接作为 OpenFeign 客户端的契约。
 */
public interface JobApi {

  /** 岗位是否存在且上架 */
  boolean isAvailable(Long jobId);

  /** 查询岗位（不存在抛 JOB_NOT_FOUND） */
  Job getById(Long id);

  /** 查询某企业下所有岗位ID */
  List<Long> listIdsByCompanyId(Long companyId);

  /** 岗位是否属于指定负责人（用于投递状态流转鉴权） */
  boolean isOwnedBy(Long jobId, Long ownerUserId);
}

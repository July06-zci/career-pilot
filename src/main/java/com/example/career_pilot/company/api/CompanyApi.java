package com.example.career_pilot.company.api;

import com.example.career_pilot.company.entity.Company;

/**
 * 企业域对外契约。
 */
public interface CompanyApi {

  /** 查询企业（不存在抛 COMPANY_NOT_FOUND） */
  Company getById(Long id);

  /** 按负责人查询企业 */
  Company getByOwnerUserId(Long ownerUserId);
}

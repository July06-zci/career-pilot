package com.example.career_pilot.company.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.career_pilot.common.exception.BusinessException;
import com.example.career_pilot.company.api.CompanyApi;
import com.example.career_pilot.company.dto.CompanyCreateRequest;
import com.example.career_pilot.company.entity.Company;
import com.example.career_pilot.company.mapper.CompanyMapper;

@Service 
public class CompanyService implements CompanyApi {
  private final CompanyMapper companyMapper;

  public CompanyService(CompanyMapper companyMapper) {
    this.companyMapper = companyMapper;
  }

  @Transactional 
  public Long create(CompanyCreateRequest req, Long ownerUserId) {
    LambdaQueryWrapper<Company> query = new LambdaQueryWrapper<>();
    query.eq(Company::getOwnerUserId, ownerUserId);
    if (companyMapper.selectCount(query) > 0) {
      throw new BusinessException("COMPANY_EXISTS", "每个用户只能创建一家企业");
    }

    Company company = new Company();
    company.setOwnerUserId(ownerUserId);
    company.setName(req.name());
    company.setStatus(0);
    companyMapper.insert(company);
    return company.getId();
  }

  public Company getById(Long id) {
    Company company = companyMapper.selectById(id);
    if (company == null) {
      throw new BusinessException("COMPANY_NOT_FOUND", "企业不存在");
    }
    return company;
  }

  public Company getByOwnerUserId(Long ownerUserId) {
    LambdaQueryWrapper<Company> query = new LambdaQueryWrapper<>();
    query.eq(Company::getOwnerUserId, ownerUserId);
    Company company = companyMapper.selectOne(query);
    if (company == null) {
      throw new BusinessException("COMPANY_NOT_FOUND", "请先创建企业再发布岗位");
    }
    return company;
  }
}

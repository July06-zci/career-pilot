package com.example.career_pilot.resume.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.career_pilot.common.exception.BusinessException;
import com.example.career_pilot.resume.api.ResumeApi;
import com.example.career_pilot.resume.dto.DownloadFile;
import com.example.career_pilot.resume.dto.ResumeVersionQuery;
import com.example.career_pilot.resume.entity.FileObject;
import com.example.career_pilot.resume.entity.Resume;
import com.example.career_pilot.resume.entity.ResumeVersion;
import com.example.career_pilot.resume.mapper.FileObjectMapper;
import com.example.career_pilot.resume.mapper.ResumeMapper;
import com.example.career_pilot.resume.mapper.ResumeVersionMapper;

@Service
public class ResumeService implements ResumeApi {
  private final ResumeMapper resumeMapper;
  private final ResumeVersionMapper versionMapper;
  private final FileObjectMapper fileObjectMapper;
  private final FileStorageService fileStorageService;

  public ResumeService(ResumeMapper resumeMapper, ResumeVersionMapper versionMapper,
      FileObjectMapper fileObjectMapper, FileStorageService fileStorageService) {
    this.resumeMapper = resumeMapper;
    this.versionMapper = versionMapper;
    this.fileObjectMapper = fileObjectMapper;
    this.fileStorageService = fileStorageService;
  }

  @Transactional
  public Long upload(Long candidateId, MultipartFile file) {
    String storageKey = fileStorageService.store(file);

    FileObject fo = new FileObject();
    fo.setOwnerId(candidateId);
    fo.setStorageKey(storageKey);
    fo.setOriginalName(file.getOriginalFilename());
    fo.setContentType(file.getContentType());
    fo.setSizeBytes(file.getSize());
    fileObjectMapper.insert(fo);

    Resume resume = resumeMapper.selectOne(
        new LambdaQueryWrapper<Resume>().eq(Resume::getCandidateId, candidateId));

    int versionNo;
    if (resume == null) {
      resume = new Resume();
      resume.setCandidateId(candidateId);
      resume.setFileId(fo.getId());
      resume.setCurrentVersion(1);
      resume.setParseStatus("NONE");
      resumeMapper.insert(resume);
      versionNo = 1;
    } else {
      versionNo = resume.getCurrentVersion() + 1;
      resume.setFileId(fo.getId());
      resume.setCurrentVersion(versionNo);
      resumeMapper.updateById(resume);
    }

    ResumeVersion version = new ResumeVersion();
    version.setResumeId(resume.getId());
    version.setVersionNo(versionNo);
    version.setFileId(fo.getId());
    version.setSource("UPLOAD");
    versionMapper.insert(version);
    return version.getId();
  }

  public Resume myResume(Long candidateId) {
    return getResume(candidateId);
  }

  public Page<ResumeVersion> versions(Long candidateId, ResumeVersionQuery query) {
    Resume resume = getResume(candidateId);
    Page<ResumeVersion> page = new Page<>(query.safePage(), query.safeSize());
    LambdaQueryWrapper<ResumeVersion> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(ResumeVersion::getResumeId, resume.getId())
           .orderByDesc(ResumeVersion::getVersionNo);
    return versionMapper.selectPage(page, wrapper);
  }

  @Transactional
  public void setCurrent(Long candidateId, Long versionId) {
    Resume resume = getResume(candidateId);
    ResumeVersion version = getVersion(versionId);
    if (!version.getResumeId().equals(resume.getId())) {
      throw new BusinessException("FORBIDDEN", "只能切换自己简历的版本");
    }
    resume.setFileId(version.getFileId());
    resume.setCurrentVersion(version.getVersionNo());
    resumeMapper.updateById(resume);
  }

  public DownloadFile download(Long candidateId, Long versionId) {
    Resume resume = getResume(candidateId);
    ResumeVersion version = getVersion(versionId);
    if (!version.getResumeId().equals(resume.getId())) {
      throw new BusinessException("FORBIDDEN", "只能下载自己简历的版本");
    }
    FileObject fo = fileObjectMapper.selectById(version.getFileId());
    return new DownloadFile(fileStorageService.load(fo.getStorageKey()), fo.getOriginalName());
  }

  private Resume getResume(Long candidateId) {
    Resume resume = resumeMapper.selectOne(
        new LambdaQueryWrapper<Resume>().eq(Resume::getCandidateId, candidateId));
    if (resume == null) {
      throw new BusinessException("RESUME_NOT_FOUND", "还没有简历，请先上传");
    }
    return resume;
  }

  private ResumeVersion getVersion(Long versionId) {
    ResumeVersion version = versionMapper.selectById(versionId);
    if (version == null) {
      throw new BusinessException("VERSION_NOT_FOUND", "版本不存在");
    }
    return version;
  }

  // ===== ResumeApi 契约实现 =====

  @Override
  public boolean isVersionOwnedBy(Long versionId, Long candidateId) {
    if (versionId == null) {
      return true;
    }
    ResumeVersion version = versionMapper.selectById(versionId);
    if (version == null) {
      return false;
    }
    Resume resume = resumeMapper.selectById(version.getResumeId());
    return resume != null && candidateId.equals(resume.getCandidateId());
  }
}

package com.example.career_pilot.resume.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.career_pilot.common.exception.BusinessException;

@Service 
public class FileStorageService {
  
  private static final long MAX_SIZE = 5L * 1024 * 1024;
  private static final Set<String> ALLOWED_EXT = Set.of("pdf", "doc", "docx");
  private static final Set<String> ALLOWED_MIME = Set.of(
    "application/pdf",
    "application/msword",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document");

  @Value("${resume.storage-dir:uploads/resumes}")
  private String storageDir;

  public String store(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new BusinessException("VALIDATION_ERROR", "文件不能为空");
    }
    if (file.getSize() > MAX_SIZE) {
      throw new BusinessException("VALIDATION_ERROR", "文件不能超过5MB");
    }

    String originalName = file.getOriginalFilename();
    String ext = getExtension(originalName);
    if (!ALLOWED_EXT.contains(ext)) {
      throw new BusinessException("VALIDATION_ERROR", "仅支持 pdf/doc/docx 格式");
    }

    String mime = file.getContentType();
    if(mime == null || !ALLOWED_MIME.contains(mime.toLowerCase(Locale.ROOT))) {
      throw new BusinessException("VALIDATION_ERROR", "文件类型不被允许");
    }

    String storageKey = UUID.randomUUID().toString().replace("-", "") + "." + ext;
    try {
      Path dir = Paths.get(storageDir).toAbsolutePath().normalize();
      Files.createDirectories(dir);
      Path target = dir.resolve(storageKey);
      Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
      return storageKey;
    } catch (IOException e) {
      throw new BusinessException("FILE_ERROR", "文件保存失败");
    }
  }

  public Path load(String storageKey) {
    Path dir = Paths.get(storageDir).toAbsolutePath().normalize();
    Path target = dir.resolve(storageKey).normalize();
    if (!target.startsWith(dir)) {
      throw new BusinessException("FORBIDDEN", "非法文件路径");
    }
    if (!Files.exists(target)) {
      throw new BusinessException("NOT_FOUND", "文件不存在");
    }
    return target;
  }

  public void delete(String storageKey) {
    if (storageKey == null) {
      return;
    }
    try {
      Files.deleteIfExists(load(storageKey));
    } catch (IOException e) {
      throw new BusinessException("FILE_ERROR", "文件删除失败");
    }
  }

  private String getExtension(String name) {
    if (name == null || !name.contains(".")) {
      return "";
    }
    return name.substring(name.lastIndexOf(".") + 1).toLowerCase(Locale.ROOT);
  }
}

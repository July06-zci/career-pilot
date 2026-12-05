package com.example.career_pilot.ai.service;

import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.example.career_pilot.ai.dto.OptimizeRequest;

@Service 
public class ResumeAiService {
  private static final Pattern PHONE = Pattern.compile("1[3-9]\\d{9}");
  private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.]+");

  private final AiTaskService aiTaskService;

  public ResumeAiService(AiTaskService aiTaskService) {
    this.aiTaskService = aiTaskService;
  }

  public String optimize(Long userId, OptimizeRequest req) {
    String experience = maskPII(req.experience());
    String systemPrompt = """
        你是专业的简历表达助手。只润色用户提供的真实经历，
        不得编造公司、项目、技术、指标或成果。
        信息不足时指出需要补充的内容。
        输出优化版本、修改理由和需要用户核实的事实。
        """;
    String userPrompt = "目标岗位：" + req.targetJob()
        + "\n用户原始经历：" + experience;
    String inputRef = "OPTIMIZE | 岗位=" + req.targetJob()
        + " | 经历长度=" + experience.length();
    return aiTaskService.execute(userId, "OPTIMIZE", inputRef, systemPrompt, userPrompt);
  }

   private String maskPII(String text) {
    if (text == null) {
      return "";
    }
    String masked = PHONE.matcher(text).replaceAll("[手机号已脱敏]");
    masked = EMAIL.matcher(masked).replaceAll("[邮箱已脱敏]");
    return masked;
  }

}

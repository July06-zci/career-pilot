package com.example.career_pilot.ai.service;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.example.career_pilot.job.entity.Job;
import com.example.career_pilot.profile.dto.ProfileSnapshot;

@Component 
public class MatchEngine {
  private static final Pattern PHONE = Pattern.compile("1[3-9]\\d{9}");
  private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.]+"); 

  private final AiTaskService aiTaskService;

  public MatchEngine(AiTaskService aiTaskService) {
    this.aiTaskService = aiTaskService;
  }

  public String evaluate(Long userId, Job job, ProfileSnapshot profile, String taskType) {
    String skills = maskPII(nullToEmpty(profile.skills()));
    String project = maskPII(nullToEmpty(profile.highlightProject()));
    int years = profile.experienceYears() == null ? 0 : profile.experienceYears();

    String systemPrompt = """
        你是专业的岗位匹配分析师。只根据提供的岗位要求和候选人能力做客观分析，
        不得编造用户信息或岗位信息。
        输出匹配分、分维度证据、差距和建议。
        评估口径必须稳定：同一份能力对同一个岗位，无论求职者视角还是招聘方视角，结论一致。
        """;

    String userPrompt = "岗位标题：" + nullToEmpty(job.getTitle())
        + "\n工作城市：" + nullToEmpty(job.getCity())
        + "\n经验要求：" + nullToEmpty(job.getExperience())
        + "\n岗位描述：" + nullToEmpty(job.getDescription())
        + "\n候选人技能：" + skills
        + "\n工作年限：" + years + "年"
        + "\n项目亮点：" + project
        + "\n期望岗位：" + nullToEmpty(profile.expectedRole());
    String inputRef = taskType + " | jobId=" + job.getId()
        + " | 技能长度=" + skills.length();
    return aiTaskService.execute(userId, taskType, inputRef, systemPrompt, userPrompt);
  }
  private String maskPII(String text) {
    String masked = PHONE.matcher(text).replaceAll("[手机号已脱敏]");
    return EMAIL.matcher(masked).replaceAll("[邮箱已脱敏]");
  }

  private String nullToEmpty(String s) {
    return s == null ? "" : s;
  }
}

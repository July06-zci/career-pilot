package com.example.career_pilot.ai.provider;

import org.springframework.stereotype.Component;

@Component("localAiProvider")
public class LocalAiProvider implements AiProvider {

  @Override
  public String generate(String systemPrompt, String userPrompt) {
    if (systemPrompt == null) {
      systemPrompt = "";
    }
    if (userPrompt == null) {
      userPrompt = "";
    }

    if (systemPrompt.contains("岗位匹配")) {
      return matchResult(userPrompt);
    }
    if (systemPrompt.contains("模拟面试")) {
      return interviewResult(userPrompt);
    }
    return optimizeResult(userPrompt);
  }

  private String matchResult(String userPrompt) {
    return """
        {
          "score": 78,
          "dimensions": [
            {"name": "技能匹配", "score": 80, "evidence": "具备Java与Spring经验"},
            {"name": "经验匹配", "score": 75, "evidence": "有相关项目经历"}
          ],
          "gaps": ["建议补充分布式系统实践"],
          "suggestions": ["突出后端性能优化成果"]
        }
        """;
  }

  private String interviewResult(String userPrompt) {
    return """
        {
          "questions": [
            {"question": "请介绍一个你主导的项目", "focus": "项目经历与责任感"},
            {"question": "如何处理高并发场景", "focus": "技术深度"}
          ],
          "framework": "用STAR法则回答：情境-任务-行动-结果",
          "evaluation": ["逻辑清晰度", "技术准确性", "结果量化"]
        }
        """;
  }

  private String optimizeResult(String userPrompt) {
    return """
        {
          "optimized": "负责核心模块开发，主导性能优化，显著提升系统稳定性与响应效率。",
          "reasons": ["使用动词开头，突出主动性", "补充了可衡量的改进方向"],
          "factsToVerify": ["请核实性能提升的具体百分比"]
        }
        """;
  }
}

package com.example.career_pilot.ai.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.career_pilot.job.entity.Job;
import com.example.career_pilot.profile.dto.ProfileSnapshot;

@ExtendWith(MockitoExtension.class)
class MatchEngineTest {
  @Mock AiTaskService aiTaskService;

  MatchEngine engine;

  @BeforeEach 
  void setUp() {
    engine = new MatchEngine(aiTaskService);
  }

  private Job job() {
    Job j = new Job();
    j.setId(1L);
    j.setTitle("Java后端");
    j.setCity("深圳");
    j.setExperience("3年");
    j.setDescription("Spring Boot");
    return j;
  }

  @Test 
  @DisplayName ("正常评估：委托给AiTaskService并返回结果")
  void evaluateOk() {
    when(aiTaskService.execute(anyLong(), anyString(), anyString(), anyString(), anyString()))
        .thenReturn("{\"score\":88}");

    ProfileSnapshot profile = new ProfileSnapshot("Java,Spring", 3, "电商项目", "Java后端");
    String result = engine.evaluate(10L, job(), profile, "MATCH");

    assertEquals("{\"score\":88}", result);
    verify(aiTaskService).execute(eq(10L), eq("MATCH"), contains("jobId=1"), anyString(), anyString());
  }

  @Test
  @DisplayName("手机号和邮箱被脱敏后再送进 Prompt")
  void masksPii() {
    when(aiTaskService.execute(anyLong(), anyString(), anyString(), anyString(), anyString()))
        .thenReturn("ok");

    ProfileSnapshot profile = new ProfileSnapshot(
        "Java 联系我 13812345678 或 a@b.com", 3, "做过AI平台", "Java后端");
    engine.evaluate(10L, job(), profile, "MATCH");

    ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
    verify(aiTaskService).execute(eq(10L), eq("MATCH"), anyString(), anyString(), promptCaptor.capture());

    String prompt = promptCaptor.getValue();
    assertFalse(prompt.contains("13812345678"));
    assertFalse(prompt.contains("a@b.com"));
    assertTrue(prompt.contains("[手机号已脱敏]"));
    assertTrue(prompt.contains("[邮箱已脱敏]"));
  }

  @Test
  @DisplayName("画像字段为 null 时按空串/0 兜底，不抛异常")
  void nullFieldsFallback() {
    when(aiTaskService.execute(anyLong(), anyString(), anyString(), anyString(), anyString()))
        .thenReturn("ok");

    ProfileSnapshot profile = new ProfileSnapshot(null, null, null, null);
    assertDoesNotThrow(() -> engine.evaluate(10L, job(), profile, "SCREEN"));

    ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
    verify(aiTaskService).execute(eq(10L), eq("SCREEN"), anyString(), anyString(), promptCaptor.capture());
    assertTrue(promptCaptor.getValue().contains("工作年限：0年"));
  }

}

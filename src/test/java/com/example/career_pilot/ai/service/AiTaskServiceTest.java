package com.example.career_pilot.ai.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.career_pilot.ai.entity.AiTask;
import com.example.career_pilot.ai.mapper.AiTaskMapper;
import com.example.career_pilot.ai.provider.AiProvider;
import com.example.career_pilot.common.exception.BusinessException;

@ExtendWith(MockitoExtension.class)
class AiTaskServiceTest {

  @Mock AiTaskMapper taskMapper;
  @Mock AiProvider aiProvider;
  @Mock AiQuotaService quotaService;

  AiTaskService service;

  @BeforeEach
  void setUp() {
    service = new AiTaskService(taskMapper, aiProvider, quotaService);
  }

  @Test
  @DisplayName("正常调用：留痕 PENDING -> SUCCESS，返回结果")
  void executeSuccess() {
    when(aiProvider.generate(anyString(), anyString())).thenReturn("{\"score\":90}");

    AtomicReference<String> statusAtInsert = new AtomicReference<>();
    doAnswer(invocation -> {
      AiTask t = invocation.getArgument(0);
      statusAtInsert.set(t.getStatus());
      return null;
    }).when(taskMapper).insert(any(AiTask.class));

    String result = service.execute(1L, "MATCH", "ref-1", "sys", "user");

    assertEquals("{\"score\":90}", result);
    assertEquals("PENDING", statusAtInsert.get());
    verify(quotaService).checkAndConsume(1L);

    ArgumentCaptor<AiTask> updateCaptor = ArgumentCaptor.forClass(AiTask.class);
    verify(taskMapper).updateById(updateCaptor.capture());
    assertEquals("SUCCESS", updateCaptor.getValue().getStatus());
    assertEquals("{\"score\":90}", updateCaptor.getValue().getResultJson());

    verify(aiProvider).generate("sys", "user");
  }

  @Test
  @DisplayName("额度用完：直接拒绝，不调用 AI，不写任务")
  void quotaExceeded() {
    doThrow(new BusinessException("AI_QUOTA_EXCEEDED", "今日AI调用次数已用完"))
        .when(quotaService).checkAndConsume(1L);

    BusinessException ex = assertThrows(BusinessException.class,
        () -> service.execute(1L, "MATCH", "ref-2", "sys", "user"));

    assertEquals("AI_QUOTA_EXCEEDED", ex.getCode());
    verifyNoInteractions(aiProvider);
    verify(taskMapper, never()).insert(any(AiTask.class));
  }

  @Test
  @DisplayName("AI 抛异常：留痕 FAILED，转成业务异常")
  void aiFailure() {
    when(aiProvider.generate(anyString(), anyString())).thenThrow(new RuntimeException("boom"));

    BusinessException ex = assertThrows(BusinessException.class,
        () -> service.execute(1L, "MATCH", "ref-3", "sys", "user"));

    assertEquals("AI_ERROR", ex.getCode());

    ArgumentCaptor<AiTask> updateCaptor = ArgumentCaptor.forClass(AiTask.class);
    verify(taskMapper).updateById(updateCaptor.capture());
    assertEquals("FAILED", updateCaptor.getValue().getStatus());
    assertEquals("boom", updateCaptor.getValue().getErrorMessage());
  }
}

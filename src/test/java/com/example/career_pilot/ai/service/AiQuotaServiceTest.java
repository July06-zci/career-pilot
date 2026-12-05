package com.example.career_pilot.ai.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

import com.example.career_pilot.ai.mapper.AiTaskMapper;
import com.example.career_pilot.common.exception.BusinessException;

@ExtendWith(MockitoExtension.class)
class AiQuotaServiceTest {

  @Mock StringRedisTemplate redisTemplate;
  @Mock AiTaskMapper taskMapper;

  AiQuotaService service;

  @BeforeEach
  void setUp() {
    service = new AiQuotaService(redisTemplate, taskMapper);
  }

  @Test
  @DisplayName("Redis 正常：额度未超，放行")
  void quotaOk() {
    when(redisTemplate.execute(any(RedisScript.class), anyList(), anyString())).thenReturn(5L);

    assertDoesNotThrow(() -> service.checkAndConsume(1L));
  }

  @Test
  @DisplayName("Redis 正常：超限抛异常，且不查库（防绕过）")
  void quotaExceededNoFallback() {
    when(redisTemplate.execute(any(RedisScript.class), anyList(), anyString())).thenReturn(11L);

    BusinessException ex = assertThrows(BusinessException.class,
        () -> service.checkAndConsume(1L));

    assertEquals("AI_QUOTA_EXCEEDED", ex.getCode());
    verifyNoInteractions(taskMapper);
  }

  @Test
  @DisplayName("Redis 挂了：降级查库，未超限放行")
  void redisDownFallbackOk() {
    when(redisTemplate.execute(any(RedisScript.class), anyList(), anyString()))
        .thenThrow(new RuntimeException("redis down"));
    when(taskMapper.selectCount(any())).thenReturn(3L);

    assertDoesNotThrow(() -> service.checkAndConsume(1L));
    verify(taskMapper).selectCount(any());
  }

  @Test
  @DisplayName("Redis 挂了 + 数据库也超限：拒绝")
  void redisDownFallbackReject() {
    when(redisTemplate.execute(any(RedisScript.class), anyList(), anyString()))
        .thenThrow(new RuntimeException("redis down"));
    when(taskMapper.selectCount(any())).thenReturn(10L);

    BusinessException ex = assertThrows(BusinessException.class,
        () -> service.checkAndConsume(1L));

    assertEquals("AI_QUOTA_EXCEEDED", ex.getCode());
  }
}

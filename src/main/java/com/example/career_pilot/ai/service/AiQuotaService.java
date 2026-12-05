package com.example.career_pilot.ai.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.career_pilot.ai.entity.AiTask;
import com.example.career_pilot.ai.mapper.AiTaskMapper;
import com.example.career_pilot.common.exception.BusinessException;

@Service
public class AiQuotaService {

  private static final Logger log = LoggerFactory.getLogger(AiQuotaService.class);
  private static final int DAILY_LIMIT = 10;
  private static final String KEY_PREFIX = "careerpilot:quota:";

  // Redis 3.2 也支持 Lua；INCR + EXPIRE 必须在同一脚本里原子执行，
  // 否则两次命令之间进程崩溃会导致 key 永不过期（额度永久锁死）。
  private static final DefaultRedisScript<Long> INCR_AND_EXPIRE = new DefaultRedisScript<>(
      "local n = redis.call('INCR', KEYS[1]) "
          + "if n == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]) end "
          + "return n", Long.class);

  private final StringRedisTemplate redisTemplate;
  private final AiTaskMapper taskMapper;

  public AiQuotaService(StringRedisTemplate redisTemplate, AiTaskMapper taskMapper) {
    this.redisTemplate = redisTemplate;
    this.taskMapper = taskMapper;
  }

  /**
   * 检查并原子地占用一次额度。超限抛 AI_QUOTA_EXCEEDED。
   * Redis 异常时降级回数据库统计，保证 AI 功能不因缓存故障整体不可用。
   */
  public void checkAndConsume(Long userId) {
    String key = KEY_PREFIX + userId + ":" + LocalDate.now();
    long secondsUntilTomorrow = Duration.between(
        LocalDateTime.now(), LocalDate.now().plusDays(1).atStartOfDay()).getSeconds();

    try {
      Long count = redisTemplate.execute(
          INCR_AND_EXPIRE, List.of(key), String.valueOf(secondsUntilTomorrow));
      if (count != null && count > DAILY_LIMIT) {
        throw new BusinessException("AI_QUOTA_EXCEEDED", "今日AI调用次数已用完");
      }
    } catch (BusinessException ex) {
      // 关键：超限是业务异常，绝不能落进下面的降级分支，
      // 否则超限后降级查库（库里可能还没到10条）会把限流绕过。
      throw ex;
    } catch (Exception ex) {
      log.warn("Redis 额度计数失败，降级到数据库统计: {}", ex.getMessage());
      checkByDatabase(userId);
    }
  }

  private void checkByDatabase(Long userId) {
    LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
    LambdaQueryWrapper<AiTask> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(AiTask::getUserId, userId)
           .ge(AiTask::getCreatedAt, todayStart);
    Long count = taskMapper.selectCount(wrapper);
    if (count != null && count >= DAILY_LIMIT) {
      throw new BusinessException("AI_QUOTA_EXCEEDED", "今日AI调用次数已用完");
    }
  }
}

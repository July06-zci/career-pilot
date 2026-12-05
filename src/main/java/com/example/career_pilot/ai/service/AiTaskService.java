package com.example.career_pilot.ai.service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.career_pilot.ai.entity.AiTask;
import com.example.career_pilot.ai.mapper.AiTaskMapper;
import com.example.career_pilot.ai.provider.AiProvider;
import com.example.career_pilot.common.exception.BusinessException;

@Service 
public class AiTaskService {
  private final AiTaskMapper taskMapper;
  private final AiProvider aiProvider;
  private final AiQuotaService quotaService;

  public AiTaskService(AiTaskMapper taskMapper, AiProvider aiProvider,
      AiQuotaService quotaService) {
    this.taskMapper = taskMapper;
    this.aiProvider = aiProvider;
    this.quotaService = quotaService;
  }

  public String execute(Long userId, String taskType, String inputRef,
      String systemPrompt, String userPrompt) {
    quotaService.checkAndConsume(userId);

    AiTask task = new AiTask();
    task.setUserId(userId);
    task.setTaskType(taskType);
    task.setInputRef(inputRef);
    task.setStatus("PENDING");
    task.setModelName("local");
    taskMapper.insert(task);

    Long start = System.currentTimeMillis();
    try {
      String result = aiProvider.generate(systemPrompt, userPrompt);
      task.setStatus("SUCCESS");
      task.setResultJson(result);
      task.setCostMs(System.currentTimeMillis() - start);
      taskMapper.updateById(task);
      return result;
    } catch (Exception e) {
      task.setStatus("FAILED");
      task.setErrorMessage(e.getMessage());
      task.setCostMs(System.currentTimeMillis() - start);
      taskMapper.updateById(task);
      throw new BusinessException("AI_ERROR", "AI服务暂时不可用，请稍后重试");
    }
  }

  public List<AiTask> myTasks(Long userId) {
    LambdaQueryWrapper<AiTask> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(AiTask::getUserId, userId)
            .orderByDesc(AiTask::getCreatedAt);
    return taskMapper.selectList(wrapper);
  }
}

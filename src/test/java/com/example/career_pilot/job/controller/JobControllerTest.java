package com.example.career_pilot.job.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.career_pilot.common.exception.BusinessException;
import com.example.career_pilot.common.exception.GlobalExceptionHandler;
import com.example.career_pilot.job.entity.Job;
import com.example.career_pilot.job.service.JobService;

@ExtendWith(MockitoExtension.class)
class JobControllerTest {

  @Mock JobService jobService;
  MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders
        .standaloneSetup(new JobController(jobService))
        .setControllerAdvice(new GlobalExceptionHandler())
        .build();
  }

  private Job job() {
    Job j = new Job();
    j.setId(1L);
    j.setTitle("Java后端");
    j.setCity("深圳");
    j.setStatus(1);
    return j;
  }

  @Test
  @DisplayName("GET /api/jobs/{id}：成功返回统一响应结构")
  void getByIdOk() throws Exception {
    when(jobService.getById(1L)).thenReturn(job());

    mockMvc.perform(get("/api/jobs/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.code").value("0"))
        .andExpect(jsonPath("$.data.title").value("Java后端"))
        .andExpect(jsonPath("$.data.city").value("深圳"));

    verify(jobService).getById(1L);
  }

  @Test
  @DisplayName("GET /api/jobs/{id}：业务异常转成统一错误码")
  void getByIdBusinessError() throws Exception {
    when(jobService.getById(99L)).thenThrow(new BusinessException("JOB_NOT_FOUND", "岗位不存在"));

    mockMvc.perform(get("/api/jobs/99"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.code").value("JOB_NOT_FOUND"))
        .andExpect(jsonPath("$.message").value("岗位不存在"));
  }

  @Test
  @DisplayName("POST /api/jobs：标题为空触发参数校验")
  void createValidationError() throws Exception {
    mockMvc.perform(post("/api/jobs")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\":\"\",\"city\":\"深圳\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
        .andExpect(jsonPath("$.message").value(
            org.hamcrest.Matchers.containsString("岗位标题")));

    verify(jobService, never()).create(any(), any());
  }
}

package com.example.career_pilot.interview.service;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.career_pilot.ai.service.AiTaskService;
import com.example.career_pilot.common.exception.BusinessException;
import com.example.career_pilot.interview.dto.InterviewAnswerRequest;
import com.example.career_pilot.interview.dto.InterviewView;
import com.example.career_pilot.interview.dto.MessageView;
import com.example.career_pilot.interview.entity.MockInterview;
import com.example.career_pilot.interview.entity.MockInterviewMessage;
import com.example.career_pilot.interview.mapper.MockInterviewMapper;
import com.example.career_pilot.interview.mapper.MockInterviewMessageMapper;
import com.example.career_pilot.job.entity.Job;
import com.example.career_pilot.job.mapper.JobMapper;

@Service
public class MockInterviewService {

  private static final int MAX_ROUNDS = 3;
  private static final Pattern PHONE = Pattern.compile("1[3-9]\\d{9}");
  private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.]+");

  private final MockInterviewMapper interviewMapper;
  private final MockInterviewMessageMapper messageMapper;
  private final JobMapper jobMapper;
  private final AiTaskService aiTaskService;

  public MockInterviewService(MockInterviewMapper interviewMapper,
      MockInterviewMessageMapper messageMapper, JobMapper jobMapper,
      AiTaskService aiTaskService) {
    this.interviewMapper = interviewMapper;
    this.messageMapper = messageMapper;
    this.jobMapper = jobMapper;
    this.aiTaskService = aiTaskService;
  }

  public InterviewView start(Long userId, Long jobId) {
    LambdaQueryWrapper<Job> jw = new LambdaQueryWrapper<>();
    jw.eq(Job::getId, jobId).eq(Job::getStatus, 1);
    Job job = jobMapper.selectOne(jw);
    if (job == null) {
      throw new BusinessException("JOB_NOT_FOUND", "岗位不存在或已下架");
    }

    MockInterview interview = new MockInterview();
    interview.setUserId(userId);
    interview.setJobId(jobId);
    interview.setStatus("IN_PROGRESS");
    interviewMapper.insert(interview);

    String systemPrompt = """
        你是专业的模拟面试官。根据岗位要求出题，一次给出3道由浅入深的题目，
        并说明每道题考察的能力。不得编造岗位信息。
        """;
    String userPrompt = "岗位标题：" + nullToEmpty(job.getTitle())
        + "\n岗位描述：" + nullToEmpty(job.getDescription())
        + "\n经验要求：" + nullToEmpty(job.getExperience());
    String inputRef = "INTERVIEW_START | jobId=" + jobId;
    String questions = aiTaskService.execute(
        userId, "INTERVIEW", inputRef, systemPrompt, userPrompt);
    saveMessage(interview.getId(), "INTERVIEWER", questions);
    return toView(interview);
  }

  public InterviewView answer(Long userId, InterviewAnswerRequest req) {
    MockInterview interview = assertOwner(req.interviewId(), userId);
    if (!"IN_PROGRESS".equals(interview.getStatus())) {
      throw new BusinessException("INTERVIEW_FINISHED", "面试已结束，不能继续作答");
    }

    String answer = maskPII(req.answer());
    saveMessage(interview.getId(), "CANDIDATE", answer);

    String systemPrompt = """
        你是专业的模拟面试官。针对用户的回答给出简短点评，指出优点和不足，
        并给出下一道追问。不得编造用户信息。
        """;
    String userPrompt = "用户回答：" + answer;
    String inputRef = "INTERVIEW_ANSWER | interviewId=" + interview.getId()
        + " | 回答长度=" + answer.length();
    String feedback = aiTaskService.execute(
        userId, "INTERVIEW", inputRef, systemPrompt, userPrompt);
    saveMessage(interview.getId(), "INTERVIEWER", feedback);

    if (countRounds(interview.getId()) >= MAX_ROUNDS) {
      interview.setStatus("FINISHED");
      interviewMapper.updateById(interview);
    }
    return toView(interview);
  }

  public InterviewView history(Long userId, Long interviewId) {
    return toView(assertOwner(interviewId, userId));
  }

  public List<MockInterview> myInterviews(Long userId) {
    LambdaQueryWrapper<MockInterview> w = new LambdaQueryWrapper<>();
    w.eq(MockInterview::getUserId, userId)
     .orderByDesc(MockInterview::getCreatedAt);
    return interviewMapper.selectList(w);
  }

  private MockInterview assertOwner(Long interviewId, Long userId) {
    MockInterview interview = interviewMapper.selectById(interviewId);
    if (interview == null) {
      throw new BusinessException("INTERVIEW_NOT_FOUND", "面试记录不存在");
    }
    if (!interview.getUserId().equals(userId)) {
      throw new BusinessException("FORBIDDEN", "无权访问该面试");
    }
    return interview;
  }

  private void saveMessage(Long interviewId, String role, String content) {
    MockInterviewMessage msg = new MockInterviewMessage();
    msg.setInterviewId(interviewId);
    msg.setRole(role);
    msg.setContent(content);
    messageMapper.insert(msg);
  }

  private long countRounds(Long interviewId) {
    LambdaQueryWrapper<MockInterviewMessage> w = new LambdaQueryWrapper<>();
    w.eq(MockInterviewMessage::getInterviewId, interviewId)
     .eq(MockInterviewMessage::getRole, "CANDIDATE");
    return messageMapper.selectCount(w);
  }

  private InterviewView toView(MockInterview interview) {
    LambdaQueryWrapper<MockInterviewMessage> w = new LambdaQueryWrapper<>();
    w.eq(MockInterviewMessage::getInterviewId, interview.getId())
     .orderByAsc(MockInterviewMessage::getId);
    List<MessageView> messages = messageMapper.selectList(w).stream()
        .map(m -> new MessageView(
            m.getId(), m.getRole(), m.getContent(), m.getCreatedAt()))
        .toList();
    return new InterviewView(
        interview.getId(), interview.getJobId(), interview.getStatus(), messages);
  }

  private String maskPII(String text) {
    if (text == null) {
      return "";
    }
    String masked = PHONE.matcher(text).replaceAll("[手机号已脱敏]");
    return EMAIL.matcher(masked).replaceAll("[邮箱已脱敏]");
  }

  private String nullToEmpty(String s) {
    return s == null ? "" : s;
  }
}

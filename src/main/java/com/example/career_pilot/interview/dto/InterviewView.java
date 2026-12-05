package com.example.career_pilot.interview.dto;

import java.util.List;

public record InterviewView(
  Long interviewId,
  Long jobId,
  String status,
  List<MessageView> messages
) {

}

package com.example.career_pilot.ai.provider;

public interface AiProvider {
  String generate(String systemPrompt, String userPrompt);
}

package com.example.career_pilot.ai.provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class FallbackAiProvider implements AiProvider {

  private static final Logger log = LoggerFactory.getLogger(FallbackAiProvider.class);

  private final AiProvider siliconFlowProvider;
  private final AiProvider localAiProvider;

  public FallbackAiProvider(
      @Qualifier("siliconFlowProvider") AiProvider siliconFlowProvider,
      @Qualifier("localAiProvider") AiProvider localAiProvider) {
    this.siliconFlowProvider = siliconFlowProvider;
    this.localAiProvider = localAiProvider;
  }

  @Override
  public String generate(String systemPrompt, String userPrompt) {
    try {
      return siliconFlowProvider.generate(systemPrompt, userPrompt);
    } catch (Exception e) {
      log.warn("真模型调用失败，降级到本地实现: {}", e.getMessage());
      return localAiProvider.generate(systemPrompt, userPrompt);
    }
  }
}

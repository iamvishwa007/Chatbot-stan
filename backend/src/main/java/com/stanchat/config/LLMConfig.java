package com.stanchat.config;

import com.stanchat.llm.GeminiFlashClient;
import com.stanchat.llm.LLMClient;
import com.stanchat.llm.MockLLMClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LLMConfig {
    @Value("${llm.provider:gemini}")
    private String provider;

    @Bean
    public LLMClient llmClient(GeminiFlashClient gemini, MockLLMClient mock) {
        return switch (provider.toLowerCase()) {
            case "mock" -> mock;
            default -> gemini;
        };
    }
}

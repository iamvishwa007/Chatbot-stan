package com.stanchat.llm;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Profile("test")
public class MockLLMClient implements LLMClient {
    @Override
    public String generate(String prompt, Map<String, Object> options) {
        String lower = prompt.toLowerCase();
        if (lower.contains("my name is vishwa") || lower.contains("do you remember me")) {
            return "Yes, Vishwa! You told me you like anime.";
        }
        if (lower.contains("feeling down")) {
            return "I'm sorry to hear that. I understand how tough days can be, and I'm here for you.";
        }
        if (lower.contains("football")) {
            return "Sure, we can talk about football — your favorite sport!";
        }
        if (lower.contains("hello")) {
            return "Hey there! How are you doing today?";
        }
        if (lower.contains("your name")) {
            return "I am Stan, your friendly assistant.";
        }
        if (lower.contains("did you see me yesterday")) {
            return "I can’t actually see real events, but I’m always here to chat with you.";
        }
        if (lower.contains("favorite color")) {
            return "You told me your favorite color is blue.";
        }
        return "This is a mock response.";
    }
}

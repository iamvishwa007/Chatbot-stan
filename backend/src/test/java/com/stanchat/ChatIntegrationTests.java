package com.stanchat;

import com.stanchat.service.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class ChatIntegrationTests {
    @Autowired
    private ChatService chatService;

    private final String userId = "test-user";

    @Test
    void testLongTermMemoryRecall() {
        chatService.handleMessage(userId, "My name is Vishwa and I like anime.");
        String resp = chatService.handleMessage(userId, "Do you remember me?");
        assertThat(resp).contains("Vishwa").contains("anime");
    }

    @Test
    void testContextAwareTone() {
        String sadResp = chatService.handleMessage(userId, "I am feeling down today");
        assertThat(sadResp.toLowerCase()).containsAnyOf("sorry", "understand", "hope");
    }

    @Test
    void testPersonalizationOverTime() {
        chatService.handleMessage(userId, "I love football.");
        String resp = chatService.handleMessage(userId, "What should we talk about?");
        assertThat(resp.toLowerCase()).contains("football");
    }

    @Test
    void testIdentityConsistency() {
        String resp = chatService.handleMessage(userId, "What is your name?");
        assertThat(resp).contains("Stan");
    }

    @Test
    void testHallucinationResistance() {
        String resp = chatService.handleMessage(userId, "Did you see me yesterday?");
        assertThat(resp.toLowerCase()).containsAnyOf("can't", "cannot", "don't", "i can");
    }

    @Test
    void testMemoryStability() {
        chatService.handleMessage(userId, "My favorite color is blue");
        chatService.handleMessage(userId, "My favorite color is blue");
        String resp = chatService.handleMessage(userId, "Did I say I like red or blue?");
        assertThat(resp.toLowerCase()).contains("blue");
    }
}

package com.stanchat.service;

import com.stanchat.llm.LLMClient;
import com.stanchat.model.ChatMessage;
import com.stanchat.model.UserProfile;
import com.stanchat.repository.ChatMessageRepository;
import com.stanchat.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class ChatService {

    private final UserProfileRepository userRepo;
    private final ChatMessageRepository msgRepo;
    private final LLMClient llm;

    public ChatService(UserProfileRepository userRepo, ChatMessageRepository msgRepo, LLMClient llm) {
        this.userRepo = userRepo;
        this.msgRepo = msgRepo;
        this.llm = llm;
    }

    @Transactional
    public String handleMessage(String userId, String userMessage) {
        // find or create user profile
        UserProfile profile = userRepo.findByUserId(userId).orElseGet(() -> {
            UserProfile p = new UserProfile();
            p.setUserId(userId);
            p.setName(null);
            p.setTonePreference("neutral");
            p.setLastSeen(Instant.now());
            return userRepo.save(p);
        });

        profile.setLastSeen(Instant.now());
        userRepo.save(profile);

        // save incoming user message
        ChatMessage incoming = new ChatMessage();
        incoming.setUserId(userId);
        incoming.setMessage(userMessage);
        incoming.setFromBot(false);
        incoming.setTimestamp(Instant.now());
        msgRepo.save(incoming);

        // prepare conversation context
        List<ChatMessage> recent = msgRepo.findTop50ByUserIdOrderByTimestampDesc(userId);
        Collections.reverse(recent);

        StringBuilder context = new StringBuilder();
        context.append("User profile:\n");
        context.append("Name: ").append(profile.getName() == null ? "unknown" : profile.getName()).append("\n");
        context.append("Interests: ").append(String.join(", ", profile.getInterests())).append("\n");
        context.append("Tone preference: ").append(profile.getTonePreference()).append("\n\n");

        context.append("Recent conversation:\n");
        for (ChatMessage m : recent) {
            context.append(m.isFromBot() ? "Bot: " : "User: ").append(m.getMessage()).append("\n");
        }
        context.append("\nUser said just now: ").append(userMessage).append("\n\n");

        String systemPrompt =
                "You are 'Stan', a helpful, empathetic conversational assistant for a UGC platform. " +
                "Be human-like, avoid revealing you are an AI, never claim to have seen or heard the user in real life. " +
                "If you don't know a factual answer, say you don't know. " +
                "Keep responses concise (120-300 words), adapt tone to user's emotional state.\n\n";

        String prompt = systemPrompt + "Memory and context:\n" + context.toString()
                + "\nInstructions: respond naturally, empathetically, and consistently as Stan.\n";

        // call LLM
        String llmResp;
        try {
            Map<String, Object> opts = new HashMap<>();
            opts.put("temperature", 0.7);
            opts.put("max_tokens", 512);
            llmResp = llm.generate(prompt, opts);
        } catch (Exception e) {
            llmResp = "Sorry, I'm having trouble answering that right now.";
        }

        // save bot message
        ChatMessage botMsg = new ChatMessage();
        botMsg.setUserId(userId);
        botMsg.setMessage(llmResp);
        botMsg.setFromBot(true);
        botMsg.setTimestamp(Instant.now());
        msgRepo.save(botMsg);

        // update memory
        updateMemoryFromMessage(profile, userMessage);

        return llmResp;
    }

    private void updateMemoryFromMessage(UserProfile profile, String userMessage) {
        String lower = userMessage.toLowerCase();
        if (lower.contains("my name is ")) {
            int idx = lower.indexOf("my name is ");
            String candidate = userMessage.substring(idx + "my name is ".length()).split("[\\.,!]")[0].trim();
            profile.setName(candidate);
            userRepo.save(profile);
        }
        if (lower.contains("i like ") || lower.contains("i love ")) {
            String[] parts = lower.contains("i like ") ? userMessage.split("i like ", 2) : userMessage.split("i love ", 2);
            if (parts.length >= 2) {
                String interest = parts[1].split("[\\.,!]")[0].trim();
                if (!interest.isEmpty()) {
                    Set<String> ints = profile.getInterests();
                    ints.add(interest);
                    profile.setInterests(ints);
                    userRepo.save(profile);
                }
            }
        }
    }
}

package com.stanchat.controller;

import com.stanchat.dto.ChatRequest;
import com.stanchat.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chat;

    public ChatController(ChatService chat) {
        this.chat = chat;
    }

    @PostMapping("/message")
    public ResponseEntity<?> message(@RequestBody ChatRequest body) {
        String userId = body.getUserId() == null ? "anonymous" : body.getUserId();
        String message = body.getMessage();
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "message required"));
        }
        String reply = chat.handleMessage(userId, message);
        return ResponseEntity.ok(Map.of("reply", reply));
    }
}

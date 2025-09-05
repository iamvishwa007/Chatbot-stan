package com.stanchat.repository;

import com.stanchat.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findTop50ByUserIdOrderByTimestampDesc(String userId);
}

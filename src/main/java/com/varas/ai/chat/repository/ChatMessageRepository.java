package com.varas.ai.chat.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.varas.ai.chat.Chat;
import com.varas.ai.chat.ChatMessage;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

	List<ChatMessage> findByChatConversationIdOrderByCreatedAtAsc(UUID conversationId);
}

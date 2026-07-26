package com.varas.ai.chat.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.varas.ai.chat.Chat;

public interface ChatRepository extends JpaRepository<Chat, Long> {

	Optional<Chat> findByConversationId(UUID uuid);
}

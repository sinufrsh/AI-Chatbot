
package com.sinu.aichatbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sinu.aichatbot.entity.Conversation;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
}

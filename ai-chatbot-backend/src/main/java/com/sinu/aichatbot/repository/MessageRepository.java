
package com.sinu.aichatbot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sinu.aichatbot.entity.Message;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByConversationIdOrderByCreatedAtAsc(Long conversationId);
}

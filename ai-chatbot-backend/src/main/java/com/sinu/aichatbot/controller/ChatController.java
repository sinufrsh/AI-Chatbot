
package com.sinu.aichatbot.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.sinu.aichatbot.dto.ChatRequest;
import com.sinu.aichatbot.dto.ChatResponse;
import com.sinu.aichatbot.entity.Conversation;
import com.sinu.aichatbot.entity.Message;
import com.sinu.aichatbot.service.GeminiService;

import jakarta.validation.Valid;

import com.sinu.aichatbot.service.ConversationService;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final GeminiService geminiService;
    private final ConversationService conversationService;

    public ChatController(
            GeminiService geminiService,
            ConversationService conversationService) {
        this.geminiService = geminiService;
        this.conversationService = conversationService;
    }

    @PostMapping("/new")
    public Long createConversation(
            @RequestParam String title) {

        return conversationService
                .createConversation(title)
                .getId();
    }

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) throws Exception {

        return geminiService.generateResponse(
                request.getQuestion(),
                request.getConversationId()
        );
    }
    
    @GetMapping("/conversations")
    public List<Conversation> getAllConversations() {
        return conversationService.getAllConversations();
    }

    @GetMapping("/{conversationId}/messages")
    public List<Message> getMessages(
            @PathVariable Long conversationId) {

        conversationService.getConversation(conversationId);

        return conversationService.getMessage(conversationId);
    }
    
    @PutMapping("/{conversationId}/title")
    public Conversation updateConversationTitle(
            @PathVariable Long conversationId,
            @RequestParam String title) {

        return conversationService.updateConversationTitle(conversationId, title);
    }
}

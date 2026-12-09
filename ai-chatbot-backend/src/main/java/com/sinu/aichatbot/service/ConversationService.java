package com.sinu.aichatbot.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sinu.aichatbot.entity.Conversation;
import com.sinu.aichatbot.entity.Message;
import com.sinu.aichatbot.exception.ResourceNotFoundException;
import com.sinu.aichatbot.repository.ConversationRepository;
import com.sinu.aichatbot.repository.MessageRepository;

@Service
public class ConversationService {

	
	private final ConversationRepository conversationRepository;
	private final MessageRepository messageRepository;
	
	 public ConversationService(
	            ConversationRepository conversationRepository,
	            MessageRepository messageRepository) {
	        this.conversationRepository = conversationRepository;
	        this.messageRepository = messageRepository;
	    }
	 
	 @Transactional
	 public Conversation createConversation(String title) {
	     Conversation conversation = new Conversation(title);
	     return conversationRepository.save(conversation);
	 }

	 @Transactional
	 public Message saveMessage(
	         Conversation conversation,
	         String role,
	         String content) {

	     Message message = new Message(role, content, conversation);
	     return messageRepository.save(message);
	 }
	 
	 @Transactional(readOnly = true)
	 public List<Message> getMessage(Long conversationId) {
	     return messageRepository
	             .findByConversationIdOrderByCreatedAtAsc(conversationId);
	 }

	 @Transactional(readOnly = true)
	 public Conversation getConversation(Long conversationId) {
	     return conversationRepository.findById(conversationId)
	             .orElseThrow(() ->
	                 new ResourceNotFoundException("Conversation not found with ID: " + conversationId )
	             );
	 }
	 
	 @Transactional(readOnly = true)
	 public List<Conversation> getAllConversations() {
	     return conversationRepository.findAll();
	 }
	 
	 @Transactional
	 public Conversation updateConversationTitle(Long conversationId, String title) {

	     Conversation conversation = getConversation(conversationId);

	     conversation.setTitle(title);

	     return conversationRepository.save(conversation);
	 }
}

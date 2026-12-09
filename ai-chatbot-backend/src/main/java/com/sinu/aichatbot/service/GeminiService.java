
package com.sinu.aichatbot.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.sinu.aichatbot.dto.ChatMessage;
import com.sinu.aichatbot.dto.ChatResponse;
import com.sinu.aichatbot.entity.Conversation;
import com.sinu.aichatbot.exception.GeminiApiException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;



@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;
    
    @Autowired
    private ConversationService conversationService;

    private final HttpClient httpClient =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(30))
                    .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    public ChatResponse generateResponse( String question,  Long conversationId) throws Exception {
    	
    	Conversation conversation =
    	        conversationService.getConversation(conversationId);

    	List<ChatMessage> history = conversationService
    	        .getMessage(conversationId)
    	        .stream()
    	        .map(message -> {
    	            ChatMessage chatMessage = new ChatMessage();
    	            chatMessage.setRole(message.getRole());
    	            chatMessage.setText(message.getContent());
    	            return chatMessage;
    	        })
    	        .toList();
    	
    	conversationService.saveMessage(
    	        conversation,
    	        "user",
    	        question
    	);

    	List<Map<String, Object>> contents = new ArrayList<>();

    	for (ChatMessage message : history) {
    	    contents.add(Map.of(
    	        "role", message.getRole(),
    	        "parts", List.of(
    	            Map.of("text", message.getText())
    	        )
    	    ));
    	}

    	// Add the latest question
    	contents.add(Map.of(
    	    "role", "user",
    	    "parts", List.of(
    	        Map.of("text", question)
    	    )
    	));

        // 1. Prepare request JSON
    	Map<String, Object> requestBody = Map.of(

    	        "systemInstruction", Map.of(
    	                "parts", List.of(
    	                        Map.of(
    	                                "text",
    	                                """
    	                                You are an experienced Java programming assistant.

    	                                Follow these rules:
    	                                1. Explain concepts in simple language.
    	                                2. Provide practical Java code examples.
    	                                3. Explain code step by step.
    	                                4. Include time complexity for coding problems.
    	                                5. Focus on Java, Spring Boot and backend development.
    	                                6. Keep answers structured and interview-friendly.
    	                                """
    	                        )
    	                )
    	        ),

    	        "contents", contents
    	);

        // 2. Convert Java object into JSON
        String json = objectMapper.writeValueAsString(requestBody);

        // 3. Build HTTP request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .timeout(Duration.ofSeconds(120))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        // 4. Send request to Gemini
        long startTime = System.currentTimeMillis();

        HttpResponse<String> response = null;

        int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            int statusCode = response.statusCode();
            System.out.println("Gemini HTTP Status: " + statusCode);
            System.out.println("Gemini Response Body: " + response.body());

            // Success
            if (statusCode >= 200 && statusCode < 300) {
                break;
            }

            // Retry only temporary server/rate-limit errors
            boolean retryable =
                    statusCode == 429 ||
                    statusCode == 500 ||
                    statusCode == 502 ||
                    statusCode == 503 ||
                    statusCode == 504;

            if (!retryable || attempt == maxAttempts) {
            	throw new GeminiApiException(
            	        "Gemini API is temporarily unavailable. Please try again later."
            	);
            }

            long waitTime = 2000L * (1L << (attempt - 1));

            System.out.println(
                    "Gemini request failed with HTTP "
                    + statusCode
                    + ". Retrying in "
                    + waitTime / 1000
                    + " seconds..."
            );

            Thread.sleep(waitTime);
        }
        long endTime = System.currentTimeMillis();

        System.out.println("Gemini response time: "
                + (endTime - startTime) + " ms");

        // 5. Handle unsuccessful response
        if (response.statusCode() < 200 ||
                response.statusCode() >= 300) {
            throw new RuntimeException(
                    "Gemini API error: HTTP "
                    + response.statusCode() + " - "
                    + response.body()
            );
        }

        // 6. Parse Gemini JSON response
        JsonNode root = objectMapper.readTree(response.body());

     // Extract AI-generated answer
     String answer = root.path("candidates")
             .path(0)
             .path("content")
             .path("parts")
             .path(0)
             .path("text")
             .asText();

     // Extract token usage
     JsonNode usage = root.path("usageMetadata");

     int promptTokens = usage.path("promptTokenCount").asInt();
     int responseTokens = usage.path("candidatesTokenCount").asInt();
     int totalTokens = usage.path("totalTokenCount").asInt();
     
     conversationService.saveMessage(
    	        conversation,
    	        "model",
    	        answer
    	);

     // Return answer and token information
     return new ChatResponse(
             answer,
             promptTokens,
             responseTokens,
             totalTokens
     );
    }
}

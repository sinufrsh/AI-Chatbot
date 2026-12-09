package com.sinu.aichatbot.dto;

public class ChatResponse {

    private String answer;
    private int promptTokens;
    private int responseTokens;
    private int totalTokens;

    public ChatResponse(String answer, int promptTokens,
                        int responseTokens, int totalTokens) {
        this.answer = answer;
        this.promptTokens = promptTokens;
        this.responseTokens = responseTokens;
        this.totalTokens = totalTokens;
    }

    public String getAnswer() {
        return answer;
    }

    public int getPromptTokens() {
        return promptTokens;
    }

    public int getResponseTokens() {
        return responseTokens;
    }

    public int getTotalTokens() {
        return totalTokens;
    }
}
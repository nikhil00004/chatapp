package com.example.chatapp.service;

import com.example.chatapp.model.AiMessage;
import com.example.chatapp.repository.AiMessageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Talks to the AI API on the server side only. The API key lives in an
 * environment variable (AI_API_KEY -> ai.api.key) and is never sent to,
 * or read by, the browser.
 */
@Service
public class AiService {

    private final AiMessageRepository aiMessageRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.api.url}")
    private String apiUrl;

    @Value("${ai.api.model}")
    private String model;

    public AiService(AiMessageRepository aiMessageRepository) {
        this.aiMessageRepository = aiMessageRepository;
    }

    public List<AiMessage> history(Long userId) {
        return aiMessageRepository.findByUserId(userId);
    }

    public void clearHistory(Long userId) {
        aiMessageRepository.deleteAllForUser(userId);
    }

    @SuppressWarnings("unchecked")
    public AiMessage chat(Long userId, String userText) {
        if (userText == null || userText.trim().isEmpty()) {
            throw new IllegalArgumentException("Message cannot be empty.");
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "AI_API_KEY is not configured on the server. Set it as an environment variable.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", apiKey);
        headers.set("anthropic-version", "2023-06-01");

        Map<String, Object> body = Map.of(
                "model", model,
                "max_tokens", 1024,
                "messages", List.of(Map.of("role", "user", "content", userText.trim()))
        );

        String aiText;
        try {
            Map<String, Object> response = restTemplate.postForObject(
                    apiUrl, new HttpEntity<>(body, headers), Map.class);
            List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
            StringBuilder sb = new StringBuilder();
            if (content != null) {
                for (Map<String, Object> block : content) {
                    if ("text".equals(block.get("type"))) {
                        sb.append((String) block.get("text"));
                    }
                }
            }
            aiText = sb.length() > 0 ? sb.toString() : "(No response from AI)";
        } catch (Exception e) {
            aiText = "Sorry, the AI Assistant is unavailable right now. Please try again later.";
        }

        AiMessage message = new AiMessage();
        message.setUserId(userId);
        message.setUserMessage(userText.trim());
        message.setAiResponse(aiText);
        return aiMessageRepository.save(message);
    }
}

package com.example.chatapp.controller;

import com.example.chatapp.model.AiMessage;
import com.example.chatapp.service.AiService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    private Long currentUserId(HttpServletRequest request) {
        return (Long) request.getSession(false).getAttribute("userId");
    }

    public record AiChatRequest(String message) {}

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody AiChatRequest req, HttpServletRequest request) {
        try {
            AiMessage message = aiService.chat(currentUserId(request), req.message());
            return ResponseEntity.ok(message);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<AiMessage>> history(HttpServletRequest request) {
        return ResponseEntity.ok(aiService.history(currentUserId(request)));
    }

    @DeleteMapping("/history")
    public ResponseEntity<?> clear(HttpServletRequest request) {
        aiService.clearHistory(currentUserId(request));
        return ResponseEntity.ok(Map.of("message", "Cleared."));
    }
}

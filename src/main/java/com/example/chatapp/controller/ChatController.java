package com.example.chatapp.controller;

import com.example.chatapp.model.Chat;
import com.example.chatapp.service.ChatService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    private Long currentUserId(HttpServletRequest request) {
        return (Long) request.getSession(false).getAttribute("userId");
    }

    public record CreateChatRequest(Long otherUserId) {}

    @GetMapping
    public ResponseEntity<List<Chat>> myChats(HttpServletRequest request) {
        return ResponseEntity.ok(chatService.listForUser(currentUserId(request)));
    }

    @PostMapping
    public ResponseEntity<?> createOrGet(@RequestBody CreateChatRequest req, HttpServletRequest request) {
        try {
            Chat chat = chatService.getOrCreateChat(currentUserId(request), req.otherUserId());
            return ResponseEntity.ok(chat);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

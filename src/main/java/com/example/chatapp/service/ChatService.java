package com.example.chatapp.service;

import com.example.chatapp.model.Chat;
import com.example.chatapp.repository.ChatRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final ChatRepository chatRepository;

    public ChatService(ChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }

    /** Finds the existing 1-to-1 chat between two users, or creates one. */
    public Chat getOrCreateChat(Long userA, Long userB) {
        if (userA.equals(userB)) {
            throw new IllegalArgumentException("Cannot start a chat with yourself.");
        }
        return chatRepository.findBetweenUsers(userA, userB)
                .orElseGet(() -> chatRepository.save(userA, userB));
    }

    public List<Chat> listForUser(Long userId) {
        return chatRepository.findChatListForUser(userId);
    }

    public Chat requireById(Long chatId) {
        return chatRepository.findById(chatId)
                .orElseThrow(() -> new IllegalArgumentException("Chat not found."));
    }

    public boolean isParticipant(Chat chat, Long userId) {
        return chat.getUser1Id().equals(userId) || chat.getUser2Id().equals(userId);
    }
}

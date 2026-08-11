package com.example.chatapp.service;

import com.example.chatapp.model.Chat;
import com.example.chatapp.model.Message;
import com.example.chatapp.repository.MessageRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatService chatService;

    public MessageService(MessageRepository messageRepository, ChatService chatService) {
        this.messageRepository = messageRepository;
        this.chatService = chatService;
    }

    public List<Message> getMessages(Long chatId, Long requesterId) {
        Chat chat = chatService.requireById(chatId);
        if (!chatService.isParticipant(chat, requesterId)) {
            throw new SecurityException("You are not part of this conversation.");
        }
        // Viewing the conversation marks the other person's messages as read.
        messageRepository.markChatAsRead(chatId, requesterId);
        return messageRepository.findByChatId(chatId);
    }

    public Message send(Long chatId, Long senderId, String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Message cannot be empty.");
        }
        if (text.length() > 4000) {
            throw new IllegalArgumentException("Message is too long.");
        }
        Chat chat = chatService.requireById(chatId);
        if (!chatService.isParticipant(chat, senderId)) {
            throw new SecurityException("You are not part of this conversation.");
        }
        Message message = new Message();
        message.setChatId(chatId);
        message.setSenderId(senderId);
        message.setMessage(text.trim());
        return messageRepository.save(message);
    }

    public void delete(Long messageId, Long requesterId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found."));
        if (!message.getSenderId().equals(requesterId)) {
            throw new SecurityException("You can only delete your own messages.");
        }
        messageRepository.deleteById(messageId);
    }
}

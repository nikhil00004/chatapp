package com.example.chatapp.service;

import com.example.chatapp.model.User;
import com.example.chatapp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> search(String query, Long requesterId) {
        if (query == null || query.isBlank()) {
            return userRepository.findAllExcept(requesterId);
        }
        return userRepository.searchByUsername(query.trim(), requesterId);
    }

    public void setOnline(Long userId) {
        userRepository.updateStatus(userId, "online");
    }

    public void setOffline(Long userId) {
        userRepository.updateStatus(userId, "offline");
    }
}

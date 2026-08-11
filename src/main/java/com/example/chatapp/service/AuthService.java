package com.example.chatapp.service;

import com.example.chatapp.model.User;
import com.example.chatapp.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public static class ValidationException extends RuntimeException {
        public ValidationException(String message) { super(message); }
    }

    public User register(String username, String email, String password) {
        username = username == null ? "" : username.trim();
        email = email == null ? "" : email.trim().toLowerCase();

        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new ValidationException("Username must be 3-20 characters (letters, numbers, underscore only).");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Please enter a valid email address.");
        }
        if (password == null || password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters.");
        }
        if (userRepository.existsByUsernameOrEmail(username, email)) {
            throw new ValidationException("Username or email is already registered.");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        return userRepository.save(user);
    }

    public Optional<User> authenticate(String usernameOrEmail, String password) {
        if (usernameOrEmail == null || password == null) return Optional.empty();
        Optional<User> userOpt = userRepository.findByUsername(usernameOrEmail.trim());
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmail(usernameOrEmail.trim().toLowerCase());
        }
        return userOpt.filter(u -> passwordEncoder.matches(password, u.getPassword()));
    }
}

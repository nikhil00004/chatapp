package com.example.chatapp.controller;

import com.example.chatapp.model.User;
import com.example.chatapp.service.AuthService;
import com.example.chatapp.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    public record RegisterRequest(String username, String email, String password) {}
    public record LoginRequest(String usernameOrEmail, String password) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req, HttpServletRequest request) {
        try {
            User user = authService.register(req.username(), req.email(), req.password());
            request.getSession(true).setAttribute("userId", user.getId());
            userService.setOnline(user.getId());
            return ResponseEntity.ok(user.withoutPassword());
        } catch (AuthService.ValidationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req, HttpServletRequest request) {
        Optional<User> userOpt = authService.authenticate(req.usernameOrEmail(), req.password());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username/email or password."));
        }
        User user = userOpt.get();
        request.getSession(true).setAttribute("userId", user.getId());
        userService.setOnline(user.getId());
        return ResponseEntity.ok(user.withoutPassword());
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) {
            Object userId = session.getAttribute("userId");
            if (userId != null) {
                userService.setOffline((Long) userId);
            }
            session.invalidate();
        }
        return ResponseEntity.ok(Map.of("message", "Logged out."));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not logged in."));
        }
        Long userId = (Long) session.getAttribute("userId");
        return userService.findById(userId)
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(u.withoutPassword()))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not logged in.")));
    }
}

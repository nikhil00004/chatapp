package com.example.chatapp.controller;

import com.example.chatapp.model.User;
import com.example.chatapp.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    private Long currentUserId(HttpServletRequest request) {
        return (Long) request.getSession(false).getAttribute("userId");
    }

    @GetMapping
    public ResponseEntity<?> listOrSearch(@RequestParam(required = false) String q, HttpServletRequest request) {
        Long me = currentUserId(request);
        List<User> users = userService.search(q, me);
        return ResponseEntity.ok(users.stream().map(User::withoutPassword).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return userService.findById(id)
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(u.withoutPassword()))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found.")));
    }
}

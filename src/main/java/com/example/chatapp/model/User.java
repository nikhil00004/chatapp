package com.example.chatapp.model;

import java.time.LocalDateTime;

public class User {
    private Long id;
    private String username;
    private String email;
    private String password; // BCrypt hash - never sent to the client
    private String profileImage;
    private String status; // "online" | "offline"
    private LocalDateTime lastSeen;
    private LocalDateTime createdAt;

    public User() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getLastSeen() { return lastSeen; }
    public void setLastSeen(LocalDateTime lastSeen) { this.lastSeen = lastSeen; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /** Returns a copy safe to serialize to JSON (no password). */
    public User withoutPassword() {
        User u = new User();
        u.id = this.id;
        u.username = this.username;
        u.email = this.email;
        u.profileImage = this.profileImage;
        u.status = this.status;
        u.lastSeen = this.lastSeen;
        u.createdAt = this.createdAt;
        return u;
    }
}

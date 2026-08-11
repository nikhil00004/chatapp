package com.example.chatapp.model;

import java.time.LocalDateTime;

public class Chat {
    private Long id;
    private Long user1Id;
    private Long user2Id;
    private LocalDateTime createdAt;

    // --- transient / joined fields for list views (not DB columns) ---
    private Long otherUserId;
    private String otherUsername;
    private String otherProfileImage;
    private String otherStatus;
    private String lastMessage;
    private LocalDateTime lastMessageAt;
    private int unreadCount;

    public Chat() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUser1Id() { return user1Id; }
    public void setUser1Id(Long user1Id) { this.user1Id = user1Id; }

    public Long getUser2Id() { return user2Id; }
    public void setUser2Id(Long user2Id) { this.user2Id = user2Id; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Long getOtherUserId() { return otherUserId; }
    public void setOtherUserId(Long otherUserId) { this.otherUserId = otherUserId; }

    public String getOtherUsername() { return otherUsername; }
    public void setOtherUsername(String otherUsername) { this.otherUsername = otherUsername; }

    public String getOtherProfileImage() { return otherProfileImage; }
    public void setOtherProfileImage(String otherProfileImage) { this.otherProfileImage = otherProfileImage; }

    public String getOtherStatus() { return otherStatus; }
    public void setOtherStatus(String otherStatus) { this.otherStatus = otherStatus; }

    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }

    public LocalDateTime getLastMessageAt() { return lastMessageAt; }
    public void setLastMessageAt(LocalDateTime lastMessageAt) { this.lastMessageAt = lastMessageAt; }

    public int getUnreadCount() { return unreadCount; }
    public void setUnreadCount(int unreadCount) { this.unreadCount = unreadCount; }
}

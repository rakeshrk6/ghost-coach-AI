package com.playmotech.ghostcoach.chat.dto;

import com.playmotech.ghostcoach.chat.ChatMessage.Role;

import java.time.LocalDateTime;
import java.util.UUID;

public class ChatMessageResponse {

    private UUID id;
    private Role role;
    private String content;
    private LocalDateTime createdAt;

    public ChatMessageResponse(UUID id, Role role, String content, LocalDateTime createdAt) {
        this.id = id;
        this.role = role;
        this.content = content;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public Role getRole() { return role; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

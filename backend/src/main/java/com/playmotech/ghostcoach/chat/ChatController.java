package com.playmotech.ghostcoach.chat;

import com.playmotech.ghostcoach.chat.dto.ChatMessageResponse;
import com.playmotech.ghostcoach.chat.dto.ChatRequest;
import com.playmotech.ghostcoach.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions/{sessionId}/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> getHistory(
            @PathVariable UUID sessionId,
            Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.ok(chatService.getHistory(sessionId, userId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ChatMessageResponse>> sendMessage(
            @PathVariable UUID sessionId,
            @Valid @RequestBody ChatRequest request,
            Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        ChatMessageResponse response = chatService.sendMessage(sessionId, userId, request.getMessage());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}

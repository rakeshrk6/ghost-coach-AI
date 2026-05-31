package com.playmotech.ghostcoach.chat;

import com.playmotech.ghostcoach.chat.dto.ChatMessageResponse;
import com.playmotech.ghostcoach.common.exception.ResourceNotFoundException;
import com.playmotech.ghostcoach.infra.ai.GeminiService;
import com.playmotech.ghostcoach.session.Session;
import com.playmotech.ghostcoach.session.SessionRepository;
import com.playmotech.ghostcoach.user.User;
import com.playmotech.ghostcoach.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {
    @Autowired
    private ChatMessageRepository chatMessageRepository;
    @Autowired
    private SessionRepository sessionRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private GeminiService geminiService;

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getHistory(UUID sessionId, UUID userId) {
        // Verify session belongs to this user
        sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        return chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ChatMessageResponse sendMessage(UUID sessionId, UUID userId, String userMessage) {
        Session session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<ChatMessage> history = chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);

        // Call Gemini first — if it fails, nothing is persisted
        String aiReply = geminiService.chatWithCoach(session, user, history, userMessage);

        chatMessageRepository.save(new ChatMessage(session, user, ChatMessage.Role.USER, userMessage));
        ChatMessage assistantMsg = chatMessageRepository.save(
                new ChatMessage(session, user, ChatMessage.Role.ASSISTANT, aiReply));

        return toResponse(assistantMsg);
    }

    private ChatMessageResponse toResponse(ChatMessage msg) {
        return new ChatMessageResponse(msg.getId(), msg.getRole(), msg.getContent(), msg.getCreatedAt());
    }
}

package com.playmotech.ghostcoach.session;

import com.playmotech.ghostcoach.common.exception.ResourceNotFoundException;
import com.playmotech.ghostcoach.infra.ai.GeminiService;
import com.playmotech.ghostcoach.infra.storage.StorageService;
import com.playmotech.ghostcoach.session.dto.SessionResponse;
import com.playmotech.ghostcoach.user.User;
import com.playmotech.ghostcoach.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionService {
    @Autowired
    private SessionRepository sessionRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StorageService storageService;
    @Autowired
    private GeminiService geminiService;

    @Transactional
    public SessionResponse analyzeAndSave(MultipartFile file, UUID userId) {
        storageService.validate(file);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        byte[] imageBytes;
        try {
            imageBytes = file.getBytes();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read uploaded file", e);
        }

        GeminiService.FeedbackResult feedback = geminiService.analyzeCricketStance(
                imageBytes, file.getContentType(), user);

        String imageUrl = storageService.upload(imageBytes);

        Session session = Session.Builder.session()
                .withId(null)
                .withUser(user)
                .withImageUrl(imageUrl)
                .withOverallScore(feedback.overallScore())
                .withStrengths(feedback.strengths())
                .withAreasToImprove(feedback.areasToImprove())
                .withPriorityFix(feedback.priorityFix())
                .withDrillSuggestion(feedback.drillSuggestion())
                .withConfidenceLevel(feedback.confidenceLevel())
                .withCreatedAt(null)
                .build();

        session = sessionRepository.save(session);
        return toResponse(session);
    }

    @Transactional(readOnly = true)
    public Page<SessionResponse> getSessionsForUser(UUID userId, int page, int size) {
        return sessionRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size))
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public SessionResponse getSession(UUID sessionId, UUID userId) {
        Session session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
        return toResponse(session);
    }

    @Transactional(readOnly = true)
    public List<BigDecimal> getProgressScores(UUID userId) {
        return sessionRepository.findScoresByUserIdOrderByCreatedAt(userId);
    }

    private SessionResponse toResponse(Session session) {
        return SessionResponse.Builder.response()
                .withId(session.getId())
                .withImageUrl(session.getImageUrl())
                .withOverallScore(session.getOverallScore())
                .withStrengths(session.getStrengths())
                .withAreasToImprove(session.getAreasToImprove())
                .withPriorityFix(session.getPriorityFix())
                .withDrillSuggestion(session.getDrillSuggestion())
                .withConfidenceLevel(session.getConfidenceLevel())
                .withCreatedAt(session.getCreatedAt())
                .build();
    }
}

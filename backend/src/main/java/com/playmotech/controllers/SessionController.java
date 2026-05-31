package com.playmotech.controllers;

import com.playmotech.ghostcoach.common.ApiResponse;
import com.playmotech.ghostcoach.session.SessionService;
import com.playmotech.ghostcoach.session.dto.SessionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {
    @Autowired
    private SessionService sessionService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<SessionResponse>> upload(
            @RequestParam("file") MultipartFile file,
            Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        SessionResponse response = sessionService.analyzeAndSave(file, userId);
        return ResponseEntity.ok(ApiResponse.ok("Analysis complete", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<SessionResponse>>> getSessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        Page<SessionResponse> sessions = sessionService.getSessionsForUser(userId, page, size);
        return ResponseEntity.ok(ApiResponse.ok(sessions));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SessionResponse>> getSession(
            @PathVariable UUID id,
            Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        SessionResponse session = sessionService.getSession(id, userId);
        return ResponseEntity.ok(ApiResponse.ok(session));
    }

    @GetMapping("/progress")
    public ResponseEntity<ApiResponse<List<BigDecimal>>> getProgress(Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.ok(sessionService.getProgressScores(userId)));
    }
}

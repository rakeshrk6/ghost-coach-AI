package com.playmotech.ghostcoach.auth;

import com.playmotech.ghostcoach.auth.dto.AuthResponse;
import com.playmotech.ghostcoach.auth.dto.LoginRequest;
import com.playmotech.ghostcoach.auth.dto.RegisterRequest;
import com.playmotech.ghostcoach.infra.security.JwtTokenProvider;
import com.playmotech.ghostcoach.user.User;
import com.playmotech.ghostcoach.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtTokenProvider tokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        User user = User.Builder.user()
                .withId(null)
                .withFullName(request.getFullName())
                .withEmail(request.getEmail().toLowerCase())
                .withPasswordHash(passwordEncoder.encode(request.getPassword()))
                .withSport(request.getSport())
                .withPosition(request.getPosition())
                .withExperienceLevel(request.getExperienceLevel())
                .build();

        user = userRepository.save(user);
        return toAuthResponse(user, tokenProvider.generateToken(user.getId(), user.getEmail()));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return toAuthResponse(user, tokenProvider.generateToken(user.getId(), user.getEmail()));
    }

    private AuthResponse toAuthResponse(User user, String token) {
        return AuthResponse.Builder.response()
                .withToken(token)
                .withTokenType("Bearer")
                .withUserId(user.getId())
                .withFullName(user.getFullName())
                .withEmail(user.getEmail())
                .withSport(user.getSport())
                .withPosition(user.getPosition())
                .withExperienceLevel(user.getExperienceLevel())
                .build();
    }
}

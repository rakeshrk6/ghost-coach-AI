package com.playmotech.ghostcoach.user;

import com.playmotech.ghostcoach.common.exception.ResourceNotFoundException;
import com.playmotech.ghostcoach.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return UserResponse.Builder.response()
                .withId(user.getId())
                .withFullName(user.getFullName())
                .withEmail(user.getEmail())
                .withSport(user.getSport())
                .withPosition(user.getPosition())
                .withExperienceLevel(user.getExperienceLevel())
                .build();
    }
}

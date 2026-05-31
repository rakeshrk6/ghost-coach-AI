package com.playmotech.ghostcoach.auth.dto;

import com.playmotech.ghostcoach.common.ExperienceLevel;

import java.util.UUID;

public class AuthResponse {

    private String token;
    private String tokenType;
    private UUID userId;
    private String fullName;
    private String email;
    private String sport;
    private String position;
    private ExperienceLevel experienceLevel;

    public AuthResponse() {}

    public AuthResponse(String token, String tokenType, UUID userId, String fullName,
                        String email, String sport, String position, ExperienceLevel experienceLevel) {
        this.token = token;
        this.tokenType = tokenType;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.sport = sport;
        this.position = position;
        this.experienceLevel = experienceLevel;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public ExperienceLevel getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(ExperienceLevel experienceLevel) { this.experienceLevel = experienceLevel; }

    public interface TokenStep     { TokenTypeStep withToken(String token); }
    public interface TokenTypeStep { UserIdStep    withTokenType(String tokenType); }
    public interface UserIdStep    { FullNameStep  withUserId(UUID userId); }
    public interface FullNameStep  { EmailStep     withFullName(String fullName); }
    public interface EmailStep     { SportStep     withEmail(String email); }
    public interface SportStep     { PositionStep  withSport(String sport); }
    public interface PositionStep  { LevelStep     withPosition(String position); }
    public interface LevelStep     { BuildStep     withExperienceLevel(ExperienceLevel level); }
    public interface BuildStep     { AuthResponse  build(); }

    public static class Builder implements TokenStep, TokenTypeStep, UserIdStep, FullNameStep,
            EmailStep, SportStep, PositionStep, LevelStep, BuildStep {

        private String token;
        private String tokenType;
        private UUID userId;
        private String fullName;
        private String email;
        private String sport;
        private String position;
        private ExperienceLevel experienceLevel;

        private Builder() {}

        public static TokenStep response() { return new Builder(); }

        @Override public TokenTypeStep withToken(String token)                     { this.token = token; return this; }
        @Override public UserIdStep    withTokenType(String tokenType)             { this.tokenType = tokenType; return this; }
        @Override public FullNameStep  withUserId(UUID userId)                     { this.userId = userId; return this; }
        @Override public EmailStep     withFullName(String fullName)               { this.fullName = fullName; return this; }
        @Override public SportStep     withEmail(String email)                     { this.email = email; return this; }
        @Override public PositionStep  withSport(String sport)                     { this.sport = sport; return this; }
        @Override public LevelStep     withPosition(String position)               { this.position = position; return this; }
        @Override public BuildStep     withExperienceLevel(ExperienceLevel level)  { this.experienceLevel = level; return this; }

        @Override
        public AuthResponse build() {
            return new AuthResponse(token, tokenType, userId, fullName, email, sport, position, experienceLevel);
        }
    }
}

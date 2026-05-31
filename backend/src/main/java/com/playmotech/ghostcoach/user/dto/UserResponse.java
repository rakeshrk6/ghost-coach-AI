package com.playmotech.ghostcoach.user.dto;

import com.playmotech.ghostcoach.common.ExperienceLevel;

import java.util.UUID;

public class UserResponse {

    private UUID id;
    private String fullName;
    private String email;
    private String sport;
    private String position;
    private ExperienceLevel experienceLevel;

    public UserResponse() {}

    public UserResponse(UUID id, String fullName, String email,
                        String sport, String position, ExperienceLevel experienceLevel) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.sport = sport;
        this.position = position;
        this.experienceLevel = experienceLevel;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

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

    public interface IdStep        { FullNameStep  withId(UUID id); }
    public interface FullNameStep  { EmailStep     withFullName(String fullName); }
    public interface EmailStep     { SportStep     withEmail(String email); }
    public interface SportStep     { PositionStep  withSport(String sport); }
    public interface PositionStep  { LevelStep     withPosition(String position); }
    public interface LevelStep     { BuildStep     withExperienceLevel(ExperienceLevel level); }
    public interface BuildStep     { UserResponse  build(); }

    public static class Builder implements IdStep, FullNameStep, EmailStep,
            SportStep, PositionStep, LevelStep, BuildStep {

        private UUID id;
        private String fullName;
        private String email;
        private String sport;
        private String position;
        private ExperienceLevel experienceLevel;

        private Builder() {}

        public static IdStep response() { return new Builder(); }

        @Override public FullNameStep withId(UUID id)                            { this.id = id; return this; }
        @Override public EmailStep    withFullName(String fullName)              { this.fullName = fullName; return this; }
        @Override public SportStep    withEmail(String email)                    { this.email = email; return this; }
        @Override public PositionStep withSport(String sport)                   { this.sport = sport; return this; }
        @Override public LevelStep    withPosition(String position)             { this.position = position; return this; }
        @Override public BuildStep    withExperienceLevel(ExperienceLevel lvl)  { this.experienceLevel = lvl; return this; }

        @Override
        public UserResponse build() {
            return new UserResponse(id, fullName, email, sport, position, experienceLevel);
        }
    }
}

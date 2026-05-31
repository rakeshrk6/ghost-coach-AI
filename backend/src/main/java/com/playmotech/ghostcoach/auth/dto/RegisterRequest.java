package com.playmotech.ghostcoach.auth.dto;

import com.playmotech.ghostcoach.common.ExperienceLevel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name must be at most 100 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @NotBlank(message = "Sport is required")
    private String sport;

    @NotBlank(message = "Position is required")
    private String position;

    @NotNull(message = "Experience level is required")
    private ExperienceLevel experienceLevel;

    public RegisterRequest() {}

    public RegisterRequest(String fullName, String email, String password,
                           String sport, String position, ExperienceLevel experienceLevel) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.sport = sport;
        this.position = position;
        this.experienceLevel = experienceLevel;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public ExperienceLevel getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(ExperienceLevel experienceLevel) { this.experienceLevel = experienceLevel; }

    public interface FullNameStep { EmailStep     withFullName(String fullName); }
    public interface EmailStep    { PasswordStep  withEmail(String email); }
    public interface PasswordStep { SportStep     withPassword(String password); }
    public interface SportStep    { PositionStep  withSport(String sport); }
    public interface PositionStep { LevelStep     withPosition(String position); }
    public interface LevelStep    { BuildStep     withExperienceLevel(ExperienceLevel level); }
    public interface BuildStep    { RegisterRequest build(); }

    public static class Builder implements FullNameStep, EmailStep, PasswordStep,
            SportStep, PositionStep, LevelStep, BuildStep {

        private String fullName;
        private String email;
        private String password;
        private String sport;
        private String position;
        private ExperienceLevel experienceLevel;

        private Builder() {}

        public static FullNameStep request() { return new Builder(); }

        @Override public EmailStep    withFullName(String fullName)             { this.fullName = fullName; return this; }
        @Override public PasswordStep withEmail(String email)                  { this.email = email; return this; }
        @Override public SportStep    withPassword(String password)            { this.password = password; return this; }
        @Override public PositionStep withSport(String sport)                  { this.sport = sport; return this; }
        @Override public LevelStep    withPosition(String position)            { this.position = position; return this; }
        @Override public BuildStep    withExperienceLevel(ExperienceLevel lvl) { this.experienceLevel = lvl; return this; }

        @Override
        public RegisterRequest build() {
            return new RegisterRequest(fullName, email, password, sport, position, experienceLevel);
        }
    }
}

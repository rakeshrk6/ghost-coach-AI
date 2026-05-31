package com.playmotech.ghostcoach.user;

import com.playmotech.ghostcoach.common.ExperienceLevel;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(unique = true, nullable = false, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 50)
    private String sport;

    @Column(nullable = false, length = 100)
    private String position;

    @Column(name = "experience_level", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ExperienceLevel experienceLevel;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected User() {}

    public User(UUID id, String fullName, String email, String passwordHash,
                String sport, String position, ExperienceLevel experienceLevel,
                LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.sport = sport;
        this.position = position;
        this.experienceLevel = experienceLevel;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public ExperienceLevel getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(ExperienceLevel experienceLevel) { this.experienceLevel = experienceLevel; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public interface IdStep              { FullNameStep       withId(UUID id); }
    public interface FullNameStep        { EmailStep          withFullName(String fullName); }
    public interface EmailStep           { PasswordHashStep   withEmail(String email); }
    public interface PasswordHashStep    { SportStep          withPasswordHash(String passwordHash); }
    public interface SportStep           { PositionStep       withSport(String sport); }
    public interface PositionStep        { ExperienceLevelStep withPosition(String position); }
    public interface ExperienceLevelStep { BuildStep          withExperienceLevel(ExperienceLevel level); }
    public interface BuildStep           { User build(); }

    public static class Builder implements IdStep, FullNameStep, EmailStep,
            PasswordHashStep, SportStep, PositionStep, ExperienceLevelStep, BuildStep {

        private UUID id;
        private String fullName;
        private String email;
        private String passwordHash;
        private String sport;
        private String position;
        private ExperienceLevel experienceLevel;

        private Builder() {}

        public static IdStep user() { return new Builder(); }

        @Override public FullNameStep       withId(UUID id)                          { this.id = id; return this; }
        @Override public EmailStep          withFullName(String fullName)             { this.fullName = fullName; return this; }
        @Override public PasswordHashStep   withEmail(String email)                  { this.email = email; return this; }
        @Override public SportStep          withPasswordHash(String passwordHash)     { this.passwordHash = passwordHash; return this; }
        @Override public PositionStep       withSport(String sport)                  { this.sport = sport; return this; }
        @Override public ExperienceLevelStep withPosition(String position)           { this.position = position; return this; }
        @Override public BuildStep          withExperienceLevel(ExperienceLevel lvl) { this.experienceLevel = lvl; return this; }

        @Override
        public User build() {
            return new User(id, fullName, email, passwordHash, sport, position, experienceLevel, null);
        }
    }
}

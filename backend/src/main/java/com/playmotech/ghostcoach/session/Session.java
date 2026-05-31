package com.playmotech.ghostcoach.session;

import com.playmotech.ghostcoach.common.ConfidenceLevel;
import com.playmotech.ghostcoach.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "sessions", indexes = {
    @Index(name = "idx_sessions_user_id_created", columnList = "user_id, created_at DESC")
})
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(name = "overall_score", nullable = false, precision = 3, scale = 1)
    private BigDecimal overallScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "strengths", nullable = false, columnDefinition = "jsonb")
    private List<String> strengths;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "areas_to_improve", nullable = false, columnDefinition = "jsonb")
    private List<String> areasToImprove;

    @Column(name = "priority_fix", nullable = false, columnDefinition = "TEXT")
    private String priorityFix;

    @Column(name = "drill_suggestion", nullable = false, columnDefinition = "TEXT")
    private String drillSuggestion;

    @Column(name = "confidence_level", nullable = false, length = 10)
    @Enumerated(EnumType.STRING)
    private ConfidenceLevel confidenceLevel;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Session() {}

    public Session(UUID id, User user, String imageUrl, BigDecimal overallScore, List<String> strengths,
        List<String> areasToImprove, String priorityFix, String drillSuggestion, ConfidenceLevel confidenceLevel,
        LocalDateTime createdAt) {
        this.id = id;
        this.user = user;
        this.imageUrl = imageUrl;
        this.overallScore = overallScore;
        this.strengths = strengths;
        this.areasToImprove = areasToImprove;
        this.priorityFix = priorityFix;
        this.drillSuggestion = drillSuggestion;
        this.confidenceLevel = confidenceLevel;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public BigDecimal getOverallScore() { return overallScore; }
    public void setOverallScore(BigDecimal overallScore) { this.overallScore = overallScore; }

    public List<String> getStrengths() { return strengths; }
    public void setStrengths(List<String> strengths) { this.strengths = strengths; }

    public List<String> getAreasToImprove() { return areasToImprove; }
    public void setAreasToImprove(List<String> areasToImprove) { this.areasToImprove = areasToImprove; }

    public String getPriorityFix() { return priorityFix; }
    public void setPriorityFix(String priorityFix) { this.priorityFix = priorityFix; }

    public String getDrillSuggestion() { return drillSuggestion; }
    public void setDrillSuggestion(String drillSuggestion) { this.drillSuggestion = drillSuggestion; }

    public ConfidenceLevel getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(ConfidenceLevel confidenceLevel) { this.confidenceLevel = confidenceLevel; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public interface IdStep            { UserStep         withId(UUID id); }
    public interface UserStep          { ImageUrlStep     withUser(User user); }
    public interface ImageUrlStep      { OverallScoreStep withImageUrl(String imageUrl); }
    public interface OverallScoreStep  { StrengthsStep    withOverallScore(BigDecimal overallScore); }
    public interface StrengthsStep     { AreasStep        withStrengths(List<String> strengths); }
    public interface AreasStep         { PriorityFixStep  withAreasToImprove(List<String> areasToImprove); }
    public interface PriorityFixStep   { DrillStep        withPriorityFix(String priorityFix); }
    public interface DrillStep         { ConfidenceStep   withDrillSuggestion(String drillSuggestion); }
    public interface ConfidenceStep    { CreatedAtStep    withConfidenceLevel(ConfidenceLevel confidenceLevel); }
    public interface CreatedAtStep     { BuildStep        withCreatedAt(LocalDateTime createdAt); }
    public interface BuildStep         { Session          build(); }

    public static class Builder implements IdStep, UserStep, ImageUrlStep, OverallScoreStep, StrengthsStep,
            AreasStep, PriorityFixStep, DrillStep, ConfidenceStep, CreatedAtStep, BuildStep {

        private UUID id;
        private User user;
        private String imageUrl;
        private BigDecimal overallScore;
        private List<String> strengths;
        private List<String> areasToImprove;
        private String priorityFix;
        private String drillSuggestion;
        private ConfidenceLevel confidenceLevel;
        private LocalDateTime createdAt;

        private Builder() {}

        public static IdStep session() { return new Builder(); }

        @Override public UserStep        withId(UUID id)                              { this.id = id; return this; }
        @Override public ImageUrlStep    withUser(User user)                          { this.user = user; return this; }
        @Override public OverallScoreStep withImageUrl(String imageUrl)              { this.imageUrl = imageUrl; return this; }
        @Override public StrengthsStep   withOverallScore(BigDecimal overallScore)   { this.overallScore = overallScore; return this; }
        @Override public AreasStep       withStrengths(List<String> strengths)       { this.strengths = strengths; return this; }
        @Override public PriorityFixStep withAreasToImprove(List<String> areas)      { this.areasToImprove = areas; return this; }
        @Override public DrillStep       withPriorityFix(String priorityFix)         { this.priorityFix = priorityFix; return this; }
        @Override public ConfidenceStep  withDrillSuggestion(String drillSuggestion) { this.drillSuggestion = drillSuggestion; return this; }
        @Override public CreatedAtStep   withConfidenceLevel(ConfidenceLevel level)  { this.confidenceLevel = level; return this; }
        @Override public BuildStep       withCreatedAt(LocalDateTime createdAt)      { this.createdAt = createdAt; return this; }

        @Override
        public Session build() {
            return new Session(id, user, imageUrl, overallScore, strengths,
                    areasToImprove, priorityFix, drillSuggestion, confidenceLevel, createdAt);
        }
    }
}

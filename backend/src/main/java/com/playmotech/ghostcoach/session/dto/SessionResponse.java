package com.playmotech.ghostcoach.session.dto;

import com.playmotech.ghostcoach.common.ConfidenceLevel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class SessionResponse {

    private UUID id;
    private String imageUrl;
    private BigDecimal overallScore;
    private List<String> strengths;
    private List<String> areasToImprove;
    private String priorityFix;
    private String drillSuggestion;
    private ConfidenceLevel confidenceLevel;
    private LocalDateTime createdAt;

    public SessionResponse() {}

    public SessionResponse(UUID id, String imageUrl, BigDecimal overallScore, List<String> strengths,
                           List<String> areasToImprove, String priorityFix, String drillSuggestion,
                           ConfidenceLevel confidenceLevel, LocalDateTime createdAt) {
        this.id = id;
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

    public interface IdStep          { ImageUrlStep    withId(UUID id); }
    public interface ImageUrlStep    { ScoreStep       withImageUrl(String imageUrl); }
    public interface ScoreStep       { StrengthsStep   withOverallScore(BigDecimal score); }
    public interface StrengthsStep   { AreasStep       withStrengths(List<String> strengths); }
    public interface AreasStep       { PriorityFixStep withAreasToImprove(List<String> areas); }
    public interface PriorityFixStep { DrillStep       withPriorityFix(String priorityFix); }
    public interface DrillStep       { ConfidenceStep  withDrillSuggestion(String drill); }
    public interface ConfidenceStep  { CreatedAtStep   withConfidenceLevel(ConfidenceLevel level); }
    public interface CreatedAtStep   { BuildStep       withCreatedAt(LocalDateTime createdAt); }
    public interface BuildStep       { SessionResponse build(); }

    public static class Builder implements IdStep, ImageUrlStep, ScoreStep, StrengthsStep,
            AreasStep, PriorityFixStep, DrillStep, ConfidenceStep, CreatedAtStep, BuildStep {

        private UUID id;
        private String imageUrl;
        private BigDecimal overallScore;
        private List<String> strengths;
        private List<String> areasToImprove;
        private String priorityFix;
        private String drillSuggestion;
        private ConfidenceLevel confidenceLevel;
        private LocalDateTime createdAt;

        private Builder() {}

        public static IdStep response() { return new Builder(); }

        @Override public ImageUrlStep    withId(UUID id)                            { this.id = id; return this; }
        @Override public ScoreStep       withImageUrl(String imageUrl)              { this.imageUrl = imageUrl; return this; }
        @Override public StrengthsStep   withOverallScore(BigDecimal score)         { this.overallScore = score; return this; }
        @Override public AreasStep       withStrengths(List<String> strengths)      { this.strengths = strengths; return this; }
        @Override public PriorityFixStep withAreasToImprove(List<String> areas)    { this.areasToImprove = areas; return this; }
        @Override public DrillStep       withPriorityFix(String priorityFix)        { this.priorityFix = priorityFix; return this; }
        @Override public ConfidenceStep  withDrillSuggestion(String drill)         { this.drillSuggestion = drill; return this; }
        @Override public CreatedAtStep   withConfidenceLevel(ConfidenceLevel lvl)  { this.confidenceLevel = lvl; return this; }
        @Override public BuildStep       withCreatedAt(LocalDateTime createdAt)    { this.createdAt = createdAt; return this; }

        @Override
        public SessionResponse build() {
            return new SessionResponse(id, imageUrl, overallScore, strengths,
                    areasToImprove, priorityFix, drillSuggestion, confidenceLevel, createdAt);
        }
    }
}

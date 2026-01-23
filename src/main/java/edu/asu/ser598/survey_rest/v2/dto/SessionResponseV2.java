package edu.asu.ser598.survey_rest.v2.dto;

import java.time.LocalDateTime;

public class SessionResponseV2 {
    private String id;
    private String surveyId;
    private String joinCode;
    private String joinUrl;
    private boolean active;
    private LocalDateTime createdAt;

    public SessionResponseV2(String id, String surveyId, String joinCode, String joinUrl, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.surveyId = surveyId;
        this.joinCode = joinCode;
        this.joinUrl = joinUrl;
        this.active = active;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getSurveyId() {
        return surveyId;
    }

    public String getJoinCode() {
        return joinCode;
    }

    public String getJoinUrl() {
        return joinUrl;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

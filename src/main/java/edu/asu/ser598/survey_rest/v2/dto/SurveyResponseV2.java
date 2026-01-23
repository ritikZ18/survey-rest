package edu.asu.ser598.survey_rest.v2.dto;

import java.time.LocalDateTime;

public class SurveyResponseV2 {
    private String id;
    private String title;
    private String description;
    private int questionCount;
    private LocalDateTime createdAt;

    public SurveyResponseV2(String id, String title, String description, int questionCount, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.questionCount = questionCount;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

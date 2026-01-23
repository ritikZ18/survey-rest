package edu.asu.ser598.survey_rest.v2.dto;

import java.time.LocalDateTime;
import java.util.List;

public class SurveyDetailResponseV2 {
    private String id;
    private String title;
    private String description;
    private LocalDateTime createdAt;
    private List<SurveyQuestionResponseV2> questions;

    public SurveyDetailResponseV2(String id, String title, String description, LocalDateTime createdAt,
                                  List<SurveyQuestionResponseV2> questions) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.createdAt = createdAt;
        this.questions = questions;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<SurveyQuestionResponseV2> getQuestions() {
        return questions;
    }
}

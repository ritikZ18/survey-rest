package edu.asu.ser598.survey_rest.v2.dto;

import java.util.List;

public class StudentSessionResponse {
    private String participantId;
    private String sessionId;
    private String surveyTitle;
    private int answeredCount;
    private int totalQuestions;
    private Integer score;
    private List<StudentQuestionResponse> questions;

    public StudentSessionResponse(String participantId, String sessionId, String surveyTitle, int answeredCount,
                                  int totalQuestions, Integer score, List<StudentQuestionResponse> questions) {
        this.participantId = participantId;
        this.sessionId = sessionId;
        this.surveyTitle = surveyTitle;
        this.answeredCount = answeredCount;
        this.totalQuestions = totalQuestions;
        this.score = score;
        this.questions = questions;
    }

    public String getParticipantId() {
        return participantId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getSurveyTitle() {
        return surveyTitle;
    }

    public int getAnsweredCount() {
        return answeredCount;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public Integer getScore() {
        return score;
    }

    public List<StudentQuestionResponse> getQuestions() {
        return questions;
    }
}

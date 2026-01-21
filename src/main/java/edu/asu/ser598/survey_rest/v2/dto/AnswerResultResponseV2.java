package edu.asu.ser598.survey_rest.v2.dto;

import java.time.LocalDateTime;

public class AnswerResultResponseV2 {
    private String questionId;
    private int answerChoice;
    private boolean correct;
    private int answeredCount;
    private int totalQuestions;
    private int score;
    private LocalDateTime answeredAt;

    public AnswerResultResponseV2(String questionId, int answerChoice, boolean correct, int answeredCount,
                                  int totalQuestions, int score, LocalDateTime answeredAt) {
        this.questionId = questionId;
        this.answerChoice = answerChoice;
        this.correct = correct;
        this.answeredCount = answeredCount;
        this.totalQuestions = totalQuestions;
        this.score = score;
        this.answeredAt = answeredAt;
    }

    public String getQuestionId() {
        return questionId;
    }

    public int getAnswerChoice() {
        return answerChoice;
    }

    public boolean isCorrect() {
        return correct;
    }

    public int getAnsweredCount() {
        return answeredCount;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getScore() {
        return score;
    }

    public LocalDateTime getAnsweredAt() {
        return answeredAt;
    }
}

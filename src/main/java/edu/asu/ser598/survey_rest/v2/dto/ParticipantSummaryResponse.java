package edu.asu.ser598.survey_rest.v2.dto;

import java.time.LocalDateTime;

public class ParticipantSummaryResponse {
    private String participantId;
    private String studentName;
    private LocalDateTime joinedAt;
    private int answeredCount;
    private int score;
    private int totalQuestions;
    private LocalDateTime completedAt;

    public ParticipantSummaryResponse(String participantId, String studentName, LocalDateTime joinedAt,
                                      int answeredCount, int score, int totalQuestions, LocalDateTime completedAt) {
        this.participantId = participantId;
        this.studentName = studentName;
        this.joinedAt = joinedAt;
        this.answeredCount = answeredCount;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.completedAt = completedAt;
    }

    public String getParticipantId() {
        return participantId;
    }

    public String getStudentName() {
        return studentName;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public int getAnsweredCount() {
        return answeredCount;
    }

    public int getScore() {
        return score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}

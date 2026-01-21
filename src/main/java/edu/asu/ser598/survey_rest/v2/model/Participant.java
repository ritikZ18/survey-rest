package edu.asu.ser598.survey_rest.v2.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "v2_participants")
public class Participant {

    @Id
    private String id;

    @ManyToOne(optional = false)
    private SurveySession session;

    private String studentName;

    private LocalDateTime joinedAt;

    private LocalDateTime completedAt;

    private int answeredCount;

    private int score;

    private int totalQuestions;

    public Participant() {
        this.id = UUID.randomUUID().toString();
        this.joinedAt = LocalDateTime.now();
    }

    public Participant(SurveySession session, String studentName, int totalQuestions) {
        this();
        this.session = session;
        this.studentName = studentName;
        this.totalQuestions = totalQuestions;
    }

    public String getId() {
        return id;
    }

    public SurveySession getSession() {
        return session;
    }

    public String getStudentName() {
        return studentName;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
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

    public void recordAnswer(boolean correct) {
        this.answeredCount += 1;
        if (correct) {
            this.score += 1;
        }
        if (this.answeredCount >= this.totalQuestions) {
            this.completedAt = LocalDateTime.now();
        }
    }
}

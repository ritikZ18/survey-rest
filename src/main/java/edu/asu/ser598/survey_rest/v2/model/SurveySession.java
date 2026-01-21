package edu.asu.ser598.survey_rest.v2.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "v2_sessions", indexes = {
    @Index(name = "idx_v2_join_code", columnList = "joinCode", unique = true)
})
public class SurveySession {

    @Id
    private String id;

    @ManyToOne(optional = false)
    private SurveyTemplate survey;

    @ManyToOne(optional = false)
    private Teacher teacher;

    private String joinCode;

    private String joinPasswordHash;

    private boolean active;

    private LocalDateTime createdAt;

    public SurveySession() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.active = true;
    }

    public SurveySession(SurveyTemplate survey, Teacher teacher, String joinCode, String joinPasswordHash) {
        this();
        this.survey = survey;
        this.teacher = teacher;
        this.joinCode = joinCode;
        this.joinPasswordHash = joinPasswordHash;
    }

    public String getId() {
        return id;
    }

    public SurveyTemplate getSurvey() {
        return survey;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public String getJoinCode() {
        return joinCode;
    }

    public String getJoinPasswordHash() {
        return joinPasswordHash;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void deactivate() {
        this.active = false;
    }
}

package edu.asu.ser598.survey_rest.v2.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "v2_surveys")
public class SurveyTemplate {

    @Id
    private String id;

    private String title;

    private String description;

    @ManyToOne(optional = false)
    private Teacher teacher;

    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "survey", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SurveyQuestion> questions = new ArrayList<>();

    public SurveyTemplate() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
    }

    public SurveyTemplate(String title, String description, Teacher teacher) {
        this();
        this.title = title;
        this.description = description;
        this.teacher = teacher;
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

    public Teacher getTeacher() {
        return teacher;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<SurveyQuestion> getQuestions() {
        return questions;
    }
}

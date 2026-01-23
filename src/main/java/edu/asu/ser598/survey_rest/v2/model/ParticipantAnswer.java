package edu.asu.ser598.survey_rest.v2.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "v2_answers", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"participant_id", "question_id"})
})
public class ParticipantAnswer {

    @Id
    private String id;

    @ManyToOne(optional = false)
    private Participant participant;

    @ManyToOne(optional = false)
    private SurveyQuestion question;

    private int answerChoice;

    private boolean correct;

    private LocalDateTime answeredAt;

    public ParticipantAnswer() {
        this.id = UUID.randomUUID().toString();
    }

    public ParticipantAnswer(Participant participant, SurveyQuestion question, int answerChoice, boolean correct) {
        this();
        this.participant = participant;
        this.question = question;
        this.answerChoice = answerChoice;
        this.correct = correct;
        this.answeredAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public Participant getParticipant() {
        return participant;
    }

    public SurveyQuestion getQuestion() {
        return question;
    }

    public int getAnswerChoice() {
        return answerChoice;
    }

    public boolean isCorrect() {
        return correct;
    }

    public LocalDateTime getAnsweredAt() {
        return answeredAt;
    }
}

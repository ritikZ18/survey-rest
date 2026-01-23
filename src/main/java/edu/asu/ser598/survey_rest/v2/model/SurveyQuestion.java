package edu.asu.ser598.survey_rest.v2.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "v2_questions")
public class SurveyQuestion {

    @Id
    private String id;

    @ManyToOne(optional = false)
    private SurveyTemplate survey;

    private String questionStem;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "v2_question_options", joinColumns = @JoinColumn(name = "question_id"))
    @Column(name = "option_value")
    private List<String> possibleAnswers = new ArrayList<>();

    private int correctAnswer;

    public SurveyQuestion() {
        this.id = UUID.randomUUID().toString();
    }

    public SurveyQuestion(SurveyTemplate survey, String questionStem, List<String> possibleAnswers, int correctAnswer) {
        this();
        this.survey = survey;
        this.questionStem = questionStem;
        this.possibleAnswers = new ArrayList<>(possibleAnswers);
        this.correctAnswer = correctAnswer;
    }

    public String getId() {
        return id;
    }

    public SurveyTemplate getSurvey() {
        return survey;
    }

    public String getQuestionStem() {
        return questionStem;
    }

    public List<String> getPossibleAnswers() {
        return possibleAnswers;
    }

    public int getCorrectAnswer() {
        return correctAnswer;
    }
}

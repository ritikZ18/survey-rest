package edu.asu.ser598.survey_rest.v2.dto;

import java.util.List;

public class StudentQuestionResponse {
    private String id;
    private String questionStem;
    private List<String> possibleAnswers;

    public StudentQuestionResponse(String id, String questionStem, List<String> possibleAnswers) {
        this.id = id;
        this.questionStem = questionStem;
        this.possibleAnswers = possibleAnswers;
    }

    public String getId() {
        return id;
    }

    public String getQuestionStem() {
        return questionStem;
    }

    public List<String> getPossibleAnswers() {
        return possibleAnswers;
    }
}

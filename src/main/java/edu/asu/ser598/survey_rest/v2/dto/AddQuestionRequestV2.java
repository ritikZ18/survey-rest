package edu.asu.ser598.survey_rest.v2.dto;

import java.util.List;

public class AddQuestionRequestV2 {
    private String questionStem;
    private List<String> possibleAnswers;
    private int correctAnswer;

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

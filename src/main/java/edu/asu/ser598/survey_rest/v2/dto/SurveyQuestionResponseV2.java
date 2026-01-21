package edu.asu.ser598.survey_rest.v2.dto;

import java.util.List;

public class SurveyQuestionResponseV2 {
    private String id;
    private String questionStem;
    private List<String> possibleAnswers;
    private int correctAnswer;

    public SurveyQuestionResponseV2(String id, String questionStem, List<String> possibleAnswers, int correctAnswer) {
        this.id = id;
        this.questionStem = questionStem;
        this.possibleAnswers = possibleAnswers;
        this.correctAnswer = correctAnswer;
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

    public int getCorrectAnswer() {
        return correctAnswer;
    }
}

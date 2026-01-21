package edu.asu.ser598.survey_rest.dto;

import java.util.List;

public class CreateSurveyItemRequest {
    private String questionStem;
    private List<String> possibleAnswers;
    private int correctAnswer;

    // getter and setters 
    public String getQuestionStem() { 
        return questionStem; 

    }
    public void setQuestionStem(String questionStem) { 
        this.questionStem = questionStem; 

    }
    public List<String> getPossibleAnswers() {
         return possibleAnswers;

     }
    public void setPossibleAnswers(List<String> possibleAnswers) { 
        this.possibleAnswers = possibleAnswers;

     }
    public int getCorrectAnswer() {
         return correctAnswer;

     }
    public void setCorrectAnswer(int correctAnswer) { 
        this.correctAnswer = correctAnswer; 

    }


    
}

package edu.asu.ser598.survey_rest.dto;

import java.util.List;

import edu.asu.ser598.survey_rest.model.SurveyItem;

public class SurveyItemResponse extends BaseResponse {
    

    private String id ; 
    private String questionStem; 
    private List<String> possibleAnswers ; 
    private int correctAnswer; 

    public SurveyItemResponse(SurveyItem item){ 
        this.id = item.getId(); 
        this.questionStem = item.getQuestionStem(); 
        this.possibleAnswers = item.getPossibleAnswers(); 
        this.correctAnswer = item.getCorrectAnswer(); 

    }

    // gtters
    public String getId() { 
        return id; 
        
    }
    public String getQuestionStem() { return questionStem;
        
     }
    public List<String> getPossibleAnswers() { 
        return possibleAnswers;
        
     }
    public int getCorrectAnswer() {
         return correctAnswer;
        
     }


}

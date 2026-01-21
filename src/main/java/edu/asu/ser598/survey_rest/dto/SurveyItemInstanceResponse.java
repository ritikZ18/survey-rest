package edu.asu.ser598.survey_rest.dto;

import edu.asu.ser598.survey_rest.model.SurveyItemInstance;

public class SurveyItemInstanceResponse extends BaseResponse {
    
    private String id; 
    private String surveyItemId; 
    private String surveyInstanceId; 
    private String questionStem; 
    private String[] possibleAnswers; 
    private int correctAnswer; 
    private Integer answerChoice; 
    private Boolean isCorrect; 
    private String state; 

       public SurveyItemInstanceResponse(SurveyItemInstance instance) {
        this.id = instance.getId();
        this.surveyItemId = instance.getSurveyItemId();
        this.surveyInstanceId = instance.getSurveyInstanceId();
        this.questionStem = instance.getQuestionStem();
        this.possibleAnswers = instance.getPossibleAnswers();
        this.answerChoice = instance.getAnswerChoice();
        this.isCorrect = instance.getIsCorrect();
        this.state = instance.getState().toString();
    }

    // getters 
    public String getId() {
         return id; 
        
    }
    public String getSurveyItemId() { 
        return surveyItemId;
        
     }
    public String getSurveyInstanceId() {
         return surveyInstanceId; 
        
    }
    public String getQuestionStem() { 
        return questionStem; 
        
    }
    public String[] getPossibleAnswers() { 
        return possibleAnswers; 
        
    }
    public Integer getAnswerChoice() {
         return answerChoice; 
        
    }
    public Boolean getIsCorrect() { 
        return isCorrect;
        
     }
    public String getState() { 
        return state; 
        
    }


}

package edu.asu.ser598.survey_rest.dto;

public class CreateSurveyInstanceRequest {
    private String surveyId; 
    private String userName; 

    public String getSurveyId(){ 
        return surveyId; 
    }
    public void setSurveyId(String surveyId){ 
        this.surveyId = surveyId; 
    }

    public String getUserName(){
        return userName;
    }
    public void setUserName(String userName){ 
        this.userName = userName;
    }
}

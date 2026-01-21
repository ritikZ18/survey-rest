package edu.asu.ser598.survey_rest.dto;

public class CreateSurveyRequest {
    private String name; 

    public String getName(){ 
        return name;
    }

    public void setName(String name){
        this.name=name;
    }
}

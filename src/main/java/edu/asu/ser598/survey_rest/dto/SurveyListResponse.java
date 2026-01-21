package edu.asu.ser598.survey_rest.dto;

import java.util.List;

import edu.asu.ser598.survey_rest.model.Survey;

public class SurveyListResponse extends BaseResponse{
    

    private List<SurveyResponse> surveys;
    private int total; 

    public SurveyListResponse(List<Survey> surveys){ 
        this.surveys = surveys.stream().map(SurveyResponse::new).toList();
        this.total = surveys.size();

    }

    public List<SurveyResponse> getSurveys(){ 
        return surveys; 
    } 
    public int getTotal(){ 
        return total; 
    }



}

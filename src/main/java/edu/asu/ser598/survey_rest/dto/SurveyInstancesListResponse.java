package edu.asu.ser598.survey_rest.dto;

import java.util.List;

import edu.asu.ser598.survey_rest.model.SurveyInstance;

public class SurveyInstancesListResponse extends  BaseResponse {
    private List<SurveyInstanceResponse> instances ; 
    private int total; 

    public SurveyInstancesListResponse(List<SurveyInstance> instances){ 
        this.instances = instances.stream().map(SurveyInstanceResponse::new).toList();
        this.total = instances.size();
        
    }

    public List<SurveyInstanceResponse> getInstances(){ 
        return instances; 
    } 
    public int getTotal(){ 
        return total; 
    }
    
}

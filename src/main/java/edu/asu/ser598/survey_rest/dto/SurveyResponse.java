package edu.asu.ser598.survey_rest.dto;

import java.util.Date;
import java.util.List;

import edu.asu.ser598.survey_rest.model.Survey;

public class SurveyResponse extends BaseResponse{

    private String id; 
    private String name ;
    private String state; 
    private List<String> surveyItemIds; 
    private Date createdAt; 

    public SurveyResponse(Survey survey){ 
        this.id = survey.getId();
        this.name = survey.getName();
        this.state = survey.getState().toString();
        this.surveyItemIds = survey.getSurveyItemIds();
        this.createdAt =  survey.getCreatedAt();
    }

    // getters
     public String getId() {
         return id; 
        
     }
    public String getName() { 
        return name;
        
     }
    public String getState() { 
        return state; 
        
    }
    public List<String> getSurveyItemIds() { 
        return surveyItemIds;
        
     }
    public Date getCreatedAt() {
         return createdAt; 
        
    }
    



    
}

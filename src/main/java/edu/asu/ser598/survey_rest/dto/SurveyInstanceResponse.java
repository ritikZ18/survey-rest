package edu.asu.ser598.survey_rest.dto;

import java.util.Date;
import java.util.List;

import edu.asu.ser598.survey_rest.model.SurveyInstance;
import edu.asu.ser598.survey_rest.model.SurveyItemInstance;

public class SurveyInstanceResponse extends BaseResponse {
    

    private String id ; 
    private String surveyId; 
    private String userName; 
    private String state; 
    private List<String> surveyItemInstanceIds;
    private Date createdAt;
    private Date completedAt;
    private Integer score;
    private int totalQuestions;

    public SurveyInstanceResponse(SurveyInstance instance){ 
         this.id = instance.getId();
        this.surveyId = instance.getSurveyId();
        this.userName = instance.getUserName();
        this.state = instance.getState().toString();
        this.surveyItemInstanceIds = instance.getSurveyItemInstanceIds();
        this.createdAt = instance.getCreatedAt();
        this.completedAt = instance.getCompletedAt();
        this.score = instance.getScore();
        this.totalQuestions = instance.getTotalQuestions();
    }

    // getters 
    public String getId() { 
        return id; 
        
    }
    public String getSurveyId() {
         return surveyId; 
        
    }
    public String getUserName() {
         return userName; 
        
    }
    public String getState() { 
        return state; 
        
    }
    public List<String> getSurveyItemInstanceIds() { 
        return surveyItemInstanceIds;
        
     }
    public Date getCreatedAt() { 
        return createdAt;
        
     }
    public Date getCompletedAt() { 
        return completedAt; 
        
    }
    public Integer getScore() { 
        return score; 
        
    }
    public int getTotalQuestions() { 
        return totalQuestions;
        
     }


    

    
}

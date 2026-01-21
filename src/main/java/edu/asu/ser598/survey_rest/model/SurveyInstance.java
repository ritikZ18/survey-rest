package edu.asu.ser598.survey_rest.model;


import java.util.*;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SurveyInstance {

    public enum State { 
        CREATED, 
        IN_PROGRESS,
        COMPLETED
    }

    @JsonProperty("id")
    private final String id; 
    
    @JsonProperty("surveyId")
    private final String surveyId ; 
    
    @JsonProperty("userName")
    private final String userName ;

    @JsonProperty("state")
    private State state;

   @JsonProperty("surveyItemInstanceIds")
    private final List<String> surveyItemInstanceIds;

    @JsonProperty("createdAt")
    private final Date createdAt;
    
    @JsonProperty("completedAt")
    private Date completedAt;
    
    @JsonProperty("score")
    private Integer score; 
    
    @JsonProperty("totalQuestions")
    private final int totalQuestions;

    public SurveyInstance(String surveyId, String userName, List<String> itemInstanceIds){ 
        this.id = UUID.randomUUID().toString();
        this.surveyId = surveyId;
        this.userName = userName;
        this.state = State.CREATED;
        this.surveyItemInstanceIds = new ArrayList<>(itemInstanceIds);
        this.createdAt = new Date();
        this.completedAt = null;
        this.score = null;
        this.totalQuestions = itemInstanceIds.size();
    }

    // constructor for recreation from storage
    public SurveyInstance(String id, String surveyId, String userName, State state, List<String> surveyItemInstanceIds, Date createdAt, Date completedAt, Integer score){ 
        this.id = id;
        this.surveyId = surveyId;
        this.userName = userName;
        this.state = state;
        this.surveyItemInstanceIds = new ArrayList<>(surveyItemInstanceIds);
        this.createdAt = createdAt;
        this.completedAt = completedAt;
        this.score = score;
        this.totalQuestions = surveyItemInstanceIds.size();
    }

    // methods 
    public void updateProgress(int completedItems){ 
        if(state == State.COMPLETED){ 
            throw new IllegalArgumentException("Cannot modify completed survey instance");
        }

        if(completedItems > 0 && completedItems < totalQuestions){ 
            state = State.IN_PROGRESS;
        }
    }

    public void complete(int correctAnswer){ 
        if(state == State.COMPLETED){ 
            throw new IllegalArgumentException("Survey INstance already done/completed");
        }

        this.state = State.COMPLETED;
        this.completedAt = new Date();
        this.score  = correctAnswer ; 
    }
    

    // getters 

    public String getId(){ 
        return id; 
    }

    public String getSurveyId() {
         return surveyId;
     }

    public String getUserName() {
         return userName; 

    }
    public State getState() {
         return state; 

    }
    public List<String> getSurveyItemInstanceIds() { 
        return new ArrayList<>(surveyItemInstanceIds); 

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
    public boolean isCompleted() { 
        return state == State.COMPLETED;
        
     }


}

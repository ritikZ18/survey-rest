package edu.asu.ser598.survey_rest.model;

import java.util.*;


import com.fasterxml.jackson.annotation.JsonProperty;

public class Survey {

    public enum State { 
        CREATED, 
        COMPLETED,
        DELETED
    }

    @JsonProperty("id")
    private final String id;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("state")
    private State state;
    
    @JsonProperty("surveyItemIds")
    private List<String> surveyItemIds;
    
    @JsonProperty("createdAt")
    private final Date createdAt;

     public Survey(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.state = State.CREATED;
        this.surveyItemIds = new ArrayList<>();
        this.createdAt = new Date();
    }

    // constructor made for recreating from storage
       public Survey(String id, String name, State state, List<String> surveyItemIds, Date createdAt) {
        this.id = id;
        this.name = name;
        this.state = state;
        this.surveyItemIds = new ArrayList<>(surveyItemIds);
        this.createdAt = createdAt;
    }

    // methods 
    public void addSurveyItem(String surveyItemId) {
    if (state == State.DELETED) {
        throw new IllegalStateException("Survey already deleted");
    }
    if (state == State.COMPLETED) {
        throw new IllegalStateException("Survey already completed");
    }
    if (surveyItemIds.size() >= 5) {
        throw new IllegalArgumentException("Survey cannot have more than 5 items");
    }
    if (!surveyItemIds.contains(surveyItemId)) {
        surveyItemIds.add(surveyItemId);
    }
}


    public void complete(){ 
        if(state == State.DELETED){ 
            throw new IllegalArgumentException("Cannot complete deleted survey");
        }
        if(state == State.COMPLETED){ 
            throw new IllegalArgumentException("Survey already completed");
        }
        this.state = State.COMPLETED;
    
    }

    public void delete(){ 
        this.state = State.DELETED;
    }

    public boolean canStartInstance(){ 
        return state == State.COMPLETED;
    
    }

    // getterss
    public String getId() { 
        return id;
        
     }
    public String getName() { 
        return name; 
        
    }
    public State getState() { 
        return state;
        
    }
    public List<String> getSurveyItemIds() { 
        return new ArrayList<>(surveyItemIds);
        
     }
    public Date getCreatedAt() {
         return createdAt; 
        
    }



    



    
}

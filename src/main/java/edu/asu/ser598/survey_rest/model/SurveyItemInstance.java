package edu.asu.ser598.survey_rest.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SurveyItemInstance {
    
    // states : NOT_COMPLETED, COMPLETTED, represents instace state of survey item on survey instance
    public enum State { 
        NOT_COMPLETED, 
        COMPLETED
    }

    @JsonProperty("id")
    private final String id; 

    @JsonProperty("surveyItemId")
    private final String surveyItemId;
    
    @JsonProperty("surveyInstanceId")
    private final String surveyInstanceId;
    
    @JsonProperty("questionStem")
    private final String questionStem;
    
    @JsonProperty("possibleAnswers")
    private final String[] possibleAnswers;
    
    @JsonProperty("correctAnswer")
    private final int correctAnswer;
    
    @JsonProperty("answerChoice")
    private Integer answerChoice; // null if not answered
    
    @JsonProperty("isCorrect")
    private Boolean isCorrect; // null if not answered
    
    @JsonProperty("state")
    private State state;

    private boolean surveyInstanceCompleted = false ; 

    public SurveyItemInstance(SurveyItem item, String surveyInstanceId){ 
        this.id = java.util.UUID.randomUUID().toString();
        this.surveyItemId = item.getId();
        this.surveyInstanceId = surveyInstanceId;
        this.questionStem = item.getQuestionStem();
        this.possibleAnswers = item.getPossibleAnswers().toArray(new String[0]);
        this.correctAnswer = item.getCorrectAnswer();
        this.answerChoice = null;
        this.isCorrect = null;
        this.state = State.NOT_COMPLETED;
    }

    public SurveyItemInstance(String id, String surveyItemId, String surveyInstanceId, String questionStem, String[] possibleAnswers, int correctAnswer, Integer answerChoice, Boolean isCorrect, State state){ 
         this.id = id;
        this.surveyItemId = surveyItemId;
        this.surveyInstanceId = surveyInstanceId;
        this.questionStem = questionStem;
        this.possibleAnswers = possibleAnswers;
        this.correctAnswer = correctAnswer;
        this.answerChoice = answerChoice;
        this.isCorrect = isCorrect;
        this.state = state;
    }

    // methods
    public void answer(int choice ){ 
        if(surveyInstanceCompleted){ 
            throw new IllegalStateException("Survey instance already completed");

        }

        if(state == State.COMPLETED){ 
            throw new IllegalStateException("Survey item already answered");
        }

        if (choice < 0 || choice >= possibleAnswers.length){ 
            throw new IllegalArgumentException("Invalid answer choice");
        }
        
        this.answerChoice = choice;
        this.isCorrect = choice == correctAnswer;
        this.state = State.COMPLETED;

    }

    public void setSurveyInstanceCompleted(){ 
        this.surveyInstanceCompleted = true;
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
    public State getState() { 
        return state;
        
     }
    public int getCorrectAnswer() {
         return correctAnswer; 
        
    }

}

package edu.asu.ser598.survey_rest.model;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SurveyItem {
    
// immutable once created 

@JsonProperty("id")
private final String id; 

@JsonProperty("questionStem")
private final String questionStem; 

@JsonProperty("possibleAnswers")
private final List<String> possibleAnswers;

@JsonProperty("correctAnswer")
private final int correctAnswer; // this is idx of correct as in possibleAnswers list


public SurveyItem(String questionItem, List<String> possibleAnswers, int correctAnswer){
    
    this.id = UUID.randomUUID().toString(); 
    this.questionStem = questionItem ; 
    this.possibleAnswers = possibleAnswers ; 
    this.correctAnswer = correctAnswer ; 

    // vlaidation
     if(correctAnswer < 0 || correctAnswer >= possibleAnswers.size()){ 
        throw new IllegalArgumentException("COrrect answer index out of bounds");
     }
     if(possibleAnswers== null || possibleAnswers.isEmpty()) { 
        throw new IllegalArgumentException("Possible answers cannot be null or empty");
     }
     if(questionItem == null || questionItem.trim().isEmpty()){ 
        throw new IllegalArgumentException("Question stem cannot be null or empty");
     }
    
}

// constructors for recreated for hte in-mem storage 
public SurveyItem(String id, String questionStem, List<String> possibleAnswers, int correctAnswer){ 
        this.id = id;
        this.questionStem = questionStem;
        this.possibleAnswers = List.copyOf(possibleAnswers);
        this.correctAnswer = correctAnswer;
}

    public SurveyItem(int correctAnswer, String id, List<String> possibleAnswers, String questionStem) {
        this.correctAnswer = correctAnswer;
        this.id = id;
        this.possibleAnswers = possibleAnswers;
        this.questionStem = questionStem;
    }

// gettes immutable 
public String getId() { 
    return id;
}

public String getQuestionStem(){ 
    return questionStem ;
}

public List<String> getPossibleAnswers(){ 
    return possibleAnswers ; 
}

public int getCorrectAnswer(){ 
    return correctAnswer;
}

}

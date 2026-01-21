package edu.asu.ser598.survey_rest.dto;

import java.util.Date;
import java.util.List;

import edu.asu.ser598.survey_rest.model.Survey;
import edu.asu.ser598.survey_rest.model.SurveyItem;

public class SurveyWithItemsResponse extends BaseResponse {

    private String id ; 
    private String name ; 
    private String state; 
    private Date createdAt; 
    private List<SurveyItemResponse> items; 

    public SurveyWithItemsResponse(Survey surveys, List<SurveyItem> items) { 
        this.id = surveys.getId();
        this.name = surveys.getName();
        this.state = surveys.getState().toString();
        this.createdAt = surveys.getCreatedAt();
        this.items = items.stream()
                        .map(SurveyItemResponse::new)
                        .toList();

    }

    // getters
    public String getId() {
         return id;

     }
    public String getName() { 
        return name;

     }
    public String getState() { return state; 

    }
    public Date getCreatedAt() { 
        return createdAt;

     }
    public List<SurveyItemResponse> getItems() { 
        return items; 

    }
    

}

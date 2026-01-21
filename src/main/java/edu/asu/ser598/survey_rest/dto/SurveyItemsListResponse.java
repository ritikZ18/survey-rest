package edu.asu.ser598.survey_rest.dto;

import java.util.List;

import edu.asu.ser598.survey_rest.model.SurveyItem;

public class SurveyItemsListResponse extends BaseResponse {

    private List<SurveyItemResponse> items;
    private int total;

    public SurveyItemsListResponse(List<SurveyItem> items) {
        this.items = items.stream().map(SurveyItemResponse::new).toList();
        this.total = items.size();
    }

    public List<SurveyItemResponse> getItems() {
        return items;
    }

    public int getTotal() {
        return total;
    }
}

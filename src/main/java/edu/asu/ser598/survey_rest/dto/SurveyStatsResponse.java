package edu.asu.ser598.survey_rest.dto;

import java.util.Map;

public class SurveyStatsResponse extends BaseResponse {

    private int surveyItems;
    private int surveys;
    private int surveyInstances;
    private int surveyItemInstances;
    private Map<String, Integer> surveyStates;
    private Map<String, Integer> instanceStates;

    public SurveyStatsResponse(
            int surveyItems,
            int surveys,
            int surveyInstances,
            int surveyItemInstances,
            Map<String, Integer> surveyStates,
            Map<String, Integer> instanceStates) {
        this.surveyItems = surveyItems;
        this.surveys = surveys;
        this.surveyInstances = surveyInstances;
        this.surveyItemInstances = surveyItemInstances;
        this.surveyStates = surveyStates;
        this.instanceStates = instanceStates;
    }

    public int getSurveyItems() {
        return surveyItems;
    }

    public int getSurveys() {
        return surveys;
    }

    public int getSurveyInstances() {
        return surveyInstances;
    }

    public int getSurveyItemInstances() {
        return surveyItemInstances;
    }

    public Map<String, Integer> getSurveyStates() {
        return surveyStates;
    }

    public Map<String, Integer> getInstanceStates() {
        return instanceStates;
    }
}

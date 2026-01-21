package edu.asu.ser598.survey_rest.v2.dto;

public class CreateSessionRequestV2 {
    private String surveyId;
    private String joinPassword;

    public String getSurveyId() {
        return surveyId;
    }

    public String getJoinPassword() {
        return joinPassword;
    }
}

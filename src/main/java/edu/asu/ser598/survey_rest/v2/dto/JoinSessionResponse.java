package edu.asu.ser598.survey_rest.v2.dto;

public class JoinSessionResponse {
    private String token;
    private String participantId;
    private String sessionId;
    private String surveyTitle;

    public JoinSessionResponse(String token, String participantId, String sessionId, String surveyTitle) {
        this.token = token;
        this.participantId = participantId;
        this.sessionId = sessionId;
        this.surveyTitle = surveyTitle;
    }

    public String getToken() {
        return token;
    }

    public String getParticipantId() {
        return participantId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getSurveyTitle() {
        return surveyTitle;
    }
}

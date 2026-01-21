package edu.asu.ser598.survey_rest.v2.dto;

public class JoinSessionRequest {
    private String joinCode;
    private String password;
    private String studentName;

    public String getJoinCode() {
        return joinCode;
    }

    public String getPassword() {
        return password;
    }

    public String getStudentName() {
        return studentName;
    }
}

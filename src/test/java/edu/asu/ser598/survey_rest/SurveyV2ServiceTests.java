package edu.asu.ser598.survey_rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.asu.ser598.survey_rest.v2.dto.AddQuestionRequestV2;
import edu.asu.ser598.survey_rest.v2.dto.AdminAuthRequest;
import edu.asu.ser598.survey_rest.v2.dto.AnswerQuestionRequestV2;
import edu.asu.ser598.survey_rest.v2.dto.AuthResponse;
import edu.asu.ser598.survey_rest.v2.dto.CreateSessionRequestV2;
import edu.asu.ser598.survey_rest.v2.dto.CreateSurveyRequestV2;
import edu.asu.ser598.survey_rest.v2.dto.JoinSessionRequest;
import edu.asu.ser598.survey_rest.v2.dto.JoinSessionResponse;
import edu.asu.ser598.survey_rest.v2.dto.ParticipantSummaryResponse;
import edu.asu.ser598.survey_rest.v2.dto.SessionResponseV2;
import edu.asu.ser598.survey_rest.v2.dto.StudentSessionResponse;
import edu.asu.ser598.survey_rest.v2.dto.SurveyDetailResponseV2;
import edu.asu.ser598.survey_rest.v2.service.SurveyV2Service;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles({ "v2", "test" })
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:survey_v2_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.open-in-view=false",
    "spring.flyway.enabled=false",
    "app.jwt.secret=test-secret-test-secret-test-secret-test-secret",
    "app.jwt.expiration-minutes=30"
})
class SurveyV2ServiceTests {

    @Autowired
    private SurveyV2Service service;

    @Test
    void fullTeacherAndStudentFlow() {
        AuthResponse auth = service.registerTeacher(buildRegister("Teacher One", "teacher@example.com", "pass123"));
        assertNotNull(auth.getId());

        AuthResponse login = service.loginTeacher(buildRegister(null, "teacher@example.com", "pass123"));
        assertNotNull(login.getToken());

        CreateSurveyRequestV2 createSurvey = new CreateSurveyRequestV2();
        createSurvey.setTitle("Math");
        createSurvey.setDescription("Numbers quiz");
        String teacherId = login.getId();
        var survey = service.createSurvey(teacherId, createSurvey);
        assertNotNull(survey.getId());

        AddQuestionRequestV2 addQuestion = new AddQuestionRequestV2();
        addQuestion.setQuestionStem("2 + 2?");
        addQuestion.setPossibleAnswers(List.of("4", "5"));
        addQuestion.setCorrectAnswer(0);
        SurveyDetailResponseV2 detail = service.addQuestion(teacherId, survey.getId(), addQuestion);
        assertEquals(1, detail.getQuestions().size());

        CreateSessionRequestV2 sessionRequest = new CreateSessionRequestV2();
        sessionRequest.setSurveyId(survey.getId());
        sessionRequest.setJoinPassword("classroom");
        SessionResponseV2 session = service.createSession(teacherId, sessionRequest);
        assertNotNull(session.getJoinCode());

        JoinSessionRequest joinRequest = new JoinSessionRequest();
        joinRequest.setJoinCode(session.getJoinCode());
        joinRequest.setPassword("classroom");
        joinRequest.setStudentName("Ada");
        JoinSessionResponse joinResponse = service.joinSession(joinRequest);
        assertNotNull(joinResponse.getParticipantId());

        StudentSessionResponse studentSession = service.getStudentSession(joinResponse.getParticipantId());
        assertEquals(1, studentSession.getTotalQuestions());

        AnswerQuestionRequestV2 answer = new AnswerQuestionRequestV2();
        answer.setAnswerChoice(0);
        service.answerQuestion(joinResponse.getParticipantId(), detail.getQuestions().get(0).getId(), answer);

        List<ParticipantSummaryResponse> participants = service.getParticipants(teacherId, session.getId());
        assertEquals(1, participants.size());
        assertEquals(1, participants.get(0).getAnsweredCount());
    }

    @Test
    void joinFailsWithBadPassword() {
        AuthResponse auth = service.registerTeacher(buildRegister("Teacher Two", "teacher2@example.com", "pass123"));

        CreateSurveyRequestV2 createSurvey = new CreateSurveyRequestV2();
        createSurvey.setTitle("Science");
        createSurvey.setDescription("Planets");
        var survey = service.createSurvey(auth.getId(), createSurvey);

        CreateSessionRequestV2 sessionRequest = new CreateSessionRequestV2();
        sessionRequest.setSurveyId(survey.getId());
        sessionRequest.setJoinPassword("secret");
        SessionResponseV2 session = service.createSession(auth.getId(), sessionRequest);

        JoinSessionRequest joinRequest = new JoinSessionRequest();
        joinRequest.setJoinCode(session.getJoinCode());
        joinRequest.setPassword("wrong");
        joinRequest.setStudentName("Sam");

        assertThrows(IllegalArgumentException.class, () -> service.joinSession(joinRequest));
    }

    private AdminAuthRequest buildRegister(String name, String email, String password) {
        AdminAuthRequest request = new AdminAuthRequest();
        request.setName(name);
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }
}

package edu.asu.ser598.survey_rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({ "v2", "test" })
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:survey_v2_web;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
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
class SurveyV2ControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void v2ControllerFlowWorksEndToEnd() throws Exception {
        String registerPayload = """
            {"name":"Teacher","email":"teacher@demo.edu","password":"pass123"}
            """;
        MvcResult registerResult = mockMvc.perform(post("/api/v2/admin/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerPayload))
            .andExpect(status().isOk())
            .andReturn();
        String teacherToken = readJson(registerResult).get("token").asText();

        String loginPayload = """
            {"email":"teacher@demo.edu","password":"pass123"}
            """;
        mockMvc.perform(post("/api/v2/admin/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginPayload))
            .andExpect(status().isOk());

        String createSurveyPayload = """
            {"title":"Intro","description":"Basics"}
            """;
        MvcResult surveyResult = mockMvc.perform(post("/api/v2/surveys")
                .header("Authorization", "Bearer " + teacherToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(createSurveyPayload))
            .andExpect(status().isOk())
            .andReturn();
        String surveyId = readJson(surveyResult).get("id").asText();

        String addQuestionPayload = """
            {"questionStem":"1+1?","possibleAnswers":["2","3"],"correctAnswer":0}
            """;
        MvcResult detailResult = mockMvc.perform(post("/api/v2/surveys/" + surveyId + "/questions")
                .header("Authorization", "Bearer " + teacherToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(addQuestionPayload))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode detailJson = readJson(detailResult);
        String questionId = detailJson.get("questions").get(0).get("id").asText();

        String createSessionPayload = """
            {"surveyId":"%s","joinPassword":"classroom"}
            """.formatted(surveyId);
        MvcResult sessionResult = mockMvc.perform(post("/api/v2/sessions")
                .header("Authorization", "Bearer " + teacherToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(createSessionPayload))
            .andExpect(status().isOk())
            .andReturn();
        String joinCode = readJson(sessionResult).get("joinCode").asText();
        String sessionId = readJson(sessionResult).get("id").asText();

        String joinPayload = """
            {"joinCode":"%s","password":"classroom","studentName":"Ada"}
            """.formatted(joinCode);
        MvcResult joinResult = mockMvc.perform(post("/api/v2/sessions/join")
                .contentType(MediaType.APPLICATION_JSON)
                .content(joinPayload))
            .andExpect(status().isOk())
            .andReturn();
        String studentToken = readJson(joinResult).get("token").asText();

        mockMvc.perform(get("/api/v2/student/session")
                .header("Authorization", "Bearer " + studentToken))
            .andExpect(status().isOk());

        String answerPayload = """
            {"answerChoice":0}
            """;
        mockMvc.perform(put("/api/v2/student/answers/" + questionId)
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(answerPayload))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v2/sessions/" + sessionId + "/participants")
                .header("Authorization", "Bearer " + teacherToken))
            .andExpect(status().isOk());
    }

    private JsonNode readJson(MvcResult result) throws Exception {
        String content = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(content);
    }
}

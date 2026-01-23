package edu.asu.ser598.survey_rest;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.asu.ser598.survey_rest.model.SurveyInstance;
import edu.asu.ser598.survey_rest.repository.InMemoryRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class SurveyControllerEdgeTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private InMemoryRepository repository;

    @BeforeEach
    void setup() {
        repository.clearAll();
    }

    @Test
    void createInstanceBeforeCompleteReturnsBadRequest() throws Exception {
        String itemId = createSurveyItem();
        String surveyId = createSurvey();

        mockMvc.perform(put("/api/surveys/{surveyId}/items/{itemId}", surveyId, itemId))
            .andExpect(status().isOk());

        String instancePayload = """
            {"surveyId":"%s","userName":"Ada"}
            """.formatted(surveyId);

        mockMvc.perform(post("/api/survey-instances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(instancePayload))
            .andExpect(status().isBadRequest());
    }

    @Test
    void answerWithMismatchedItemInstanceReturnsBadRequest() throws Exception {
        String itemId = createSurveyItem();
        String surveyId = createSurvey();

        mockMvc.perform(put("/api/surveys/{surveyId}/items/{itemId}", surveyId, itemId))
            .andExpect(status().isOk());
        mockMvc.perform(put("/api/surveys/{surveyId}/complete", surveyId))
            .andExpect(status().isOk());

        String instancePayload = """
            {"surveyId":"%s","userName":"Ada"}
            """.formatted(surveyId);
        MvcResult firstInstance = mockMvc.perform(post("/api/survey-instances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(instancePayload))
            .andExpect(status().isCreated())
            .andReturn();
        String instanceId = objectMapper.readTree(firstInstance.getResponse().getContentAsString()).get("id").asText();

        String secondPayload = """
            {"surveyId":"%s","userName":"Bob"}
            """.formatted(surveyId);
        MvcResult secondInstance = mockMvc.perform(post("/api/survey-instances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(secondPayload))
            .andExpect(status().isCreated())
            .andReturn();
        String secondInstanceId = objectMapper.readTree(secondInstance.getResponse().getContentAsString()).get("id").asText();

        SurveyInstance otherInstance = repository.getSurveyInstance(secondInstanceId).orElseThrow();
        List<String> otherItemIds = otherInstance.getSurveyItemInstanceIds();
        assertNotEquals(instanceId, otherInstance.getId());

        String answerPayload = """
            {"answerChoice":0}
            """;
        mockMvc.perform(put("/api/survey-instances/{instanceId}/items/{itemInstanceId}/answer",
                instanceId, otherItemIds.get(0))
                .contentType(MediaType.APPLICATION_JSON)
                .content(answerPayload))
            .andExpect(status().isBadRequest());
    }

    @Test
    void getSurveyItemsForMissingSurveyReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/surveys/{surveyId}/items", "missing"))
            .andExpect(status().isNotFound());
    }

    @Test
    void invalidSurveyInstanceStateReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/survey-instances?state=unknown"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void deleteMissingSurveyReturnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/surveys/{surveyId}", "missing"))
            .andExpect(status().isNotFound());
    }

    private String createSurveyItem() throws Exception {
        String payload = """
            {
              "questionStem": "2 + 2?",
              "possibleAnswers": ["4", "5"],
              "correctAnswer": 0
            }
            """;
        MvcResult result = mockMvc.perform(post("/api/survey-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }

    private String createSurvey() throws Exception {
        String payload = """
            {"name":"Math Quiz"}
            """;
        MvcResult result = mockMvc.perform(post("/api/surveys")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }
}

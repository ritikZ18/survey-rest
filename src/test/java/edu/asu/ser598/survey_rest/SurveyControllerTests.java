package edu.asu.ser598.survey_rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;

import edu.asu.ser598.survey_rest.model.SurveyInstance;
import edu.asu.ser598.survey_rest.repository.InMemoryRepository;

@SpringBootTest
@AutoConfigureMockMvc
class SurveyControllerTests {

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
    void createSurveyItemAndList() throws Exception {
        String payload = """
            {
              "questionStem": "Capital of France?",
              "possibleAnswers": ["Paris", "London"],
              "correctAnswer": 0
            }
            """;

        mockMvc.perform(post("/api/survey-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists());

        mockMvc.perform(get("/api/survey-items"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void fullSurveyFlowCreatesInstanceAndStats() throws Exception {
        String itemPayload = """
            {
              "questionStem": "2 + 2?",
              "possibleAnswers": ["4", "5"],
              "correctAnswer": 0
            }
            """;
        MvcResult itemResult = mockMvc.perform(post("/api/survey-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(itemPayload))
            .andExpect(status().isCreated())
            .andReturn();
        String itemId = objectMapper.readTree(itemResult.getResponse().getContentAsString()).get("id").asText();

        String surveyPayload = """
            {
              "name": "Math Quiz"
            }
            """;
        MvcResult surveyResult = mockMvc.perform(post("/api/surveys")
                .contentType(MediaType.APPLICATION_JSON)
                .content(surveyPayload))
            .andExpect(status().isCreated())
            .andReturn();
        String surveyId = objectMapper.readTree(surveyResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(put("/api/surveys/{surveyId}/items/{itemId}", surveyId, itemId))
            .andExpect(status().isOk());

        mockMvc.perform(put("/api/surveys/{surveyId}/complete", surveyId))
            .andExpect(status().isOk());

        String instancePayload = """
            {
              "surveyId": "%s",
              "userName": "Ada"
            }
            """.formatted(surveyId);
        MvcResult instanceResult = mockMvc.perform(post("/api/survey-instances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(instancePayload))
            .andExpect(status().isCreated())
            .andReturn();
        String instanceId = objectMapper.readTree(instanceResult.getResponse().getContentAsString()).get("id").asText();

        SurveyInstance instance = repository.getSurveyInstance(instanceId).orElseThrow();
        List<String> itemInstanceIds = instance.getSurveyItemInstanceIds();

        String answerPayload = """
            {
              "answerChoice": 0
            }
            """;
        mockMvc.perform(put("/api/survey-instances/{instanceId}/items/{itemInstanceId}/answer", instanceId, itemInstanceIds.get(0))
                .contentType(MediaType.APPLICATION_JSON)
                .content(answerPayload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("COMPLETED"));

        mockMvc.perform(get("/api/stats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.surveyItems").value(1))
            .andExpect(jsonPath("$.surveys").value(1))
            .andExpect(jsonPath("$.surveyInstances").value(1))
            .andExpect(jsonPath("$.surveyItemInstances").value(1));
    }
}

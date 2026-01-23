package edu.asu.ser598.survey_rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.asu.ser598.survey_rest.repository.InMemoryRepository;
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
class SurveyItemControllerEdgeTests {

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
    void createSurveyItemRejectsInvalidPayload() throws Exception {
        String payload = """
            {
              "questionStem": "",
              "possibleAnswers": ["A", "B"],
              "correctAnswer": 0
            }
            """;

        mockMvc.perform(post("/api/survey-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isBadRequest());
    }

    @Test
    void getSurveyItemReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/survey-items/{itemId}", "missing"))
            .andExpect(status().isNotFound());
    }

    @Test
    void createAndGetSurveyItem() throws Exception {
        String payload = """
            {
              "questionStem": "Capital of Spain?",
              "possibleAnswers": ["Madrid", "Lisbon"],
              "correctAnswer": 0
            }
            """;

        MvcResult result = mockMvc.perform(post("/api/survey-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andReturn();

        String itemId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/survey-items/{itemId}", itemId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.questionStem").value("Capital of Spain?"));
    }
}

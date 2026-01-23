package edu.asu.ser598.survey_rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.asu.ser598.survey_rest.repository.InMemoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SurveyAnalyticsControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InMemoryRepository repository;

    @BeforeEach
    void setup() {
        repository.clearAll();
    }

    @Test
    void statsReturnsZeroCountsAndStateBreakdown() throws Exception {
        mockMvc.perform(get("/api/stats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.surveyItems").value(0))
            .andExpect(jsonPath("$.surveys").value(0))
            .andExpect(jsonPath("$.surveyInstances").value(0))
            .andExpect(jsonPath("$.surveyItemInstances").value(0))
            .andExpect(jsonPath("$.surveyStates.CREATED").value(0))
            .andExpect(jsonPath("$.surveyStates.COMPLETED").value(0))
            .andExpect(jsonPath("$.surveyStates.DELETED").value(0))
            .andExpect(jsonPath("$.instanceStates.CREATED").value(0))
            .andExpect(jsonPath("$.instanceStates.IN_PROGRESS").value(0))
            .andExpect(jsonPath("$.instanceStates.COMPLETED").value(0));
    }
}

package edu.asu.ser598.survey_rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ApiRootControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void apiRootReturnsMetadata() throws Exception {
        mockMvc.perform(get("/api"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Survey API is running"))
            .andExpect(jsonPath("$.docs").value("/swagger-ui.html"))
            .andExpect(jsonPath("$.ui").value("/"))
            .andExpect(jsonPath("$.base").value("/api"))
            .andExpect(jsonPath("$.stats").value("/api/stats"));
    }
}

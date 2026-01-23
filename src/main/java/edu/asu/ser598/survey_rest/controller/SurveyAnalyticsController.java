package edu.asu.ser598.survey_rest.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import edu.asu.ser598.survey_rest.dto.SurveyStatsResponse;
import edu.asu.ser598.survey_rest.service.SurveyService;

@RestController
@RequestMapping("/api")
@Tag(name = "Survey Analytics API", description = "Insights endpoints for survey health and stats")
@CrossOrigin(origins = "*")
public class SurveyAnalyticsController {

    @Autowired
    private SurveyService surveyService;

    @Operation(summary = "Get survey stats",
            description = "Returns counts and state breakdowns for surveys and instances")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Survey stats retrieved")
    })
    @GetMapping("/stats")
    public ResponseEntity<SurveyStatsResponse> getStats() {
        SurveyStatsResponse response = surveyService.getSurveyStats();
        response.addLink("self", "/api/stats");
        response.addLink("surveys", "/api/surveys");
        response.addLink("survey-items", "/api/survey-items");
        return ResponseEntity.ok(response);
    }
}

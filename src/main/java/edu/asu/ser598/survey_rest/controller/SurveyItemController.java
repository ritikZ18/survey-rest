package edu.asu.ser598.survey_rest.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import edu.asu.ser598.survey_rest.dto.CreateSurveyItemRequest;
import edu.asu.ser598.survey_rest.dto.SurveyItemResponse;
import edu.asu.ser598.survey_rest.dto.SurveyItemsListResponse;
import edu.asu.ser598.survey_rest.model.SurveyItem;
import edu.asu.ser598.survey_rest.service.SurveyService;

@RestController
@RequestMapping("/api")
@Tag(name = "Survey Item API", description = "Catalog endpoints for survey items")
@CrossOrigin(origins = "*")
public class SurveyItemController {

    @Autowired
    private SurveyService surveyService;

    // API 1 : creating survey item
    @Operation(summary = "Create new survey item",
            description = "Creates MCSA question with stem, possible answers, and correct answer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Survey item created successfully",
                content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = SurveyItem.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/survey-items")
    public ResponseEntity<SurveyItemResponse> createSurveyItem(@RequestBody CreateSurveyItemRequest request) {
        try {
            SurveyItem item = surveyService.createSurveyItem(
                request.getQuestionStem(),
                request.getPossibleAnswers(),
                request.getCorrectAnswer()
            );

            SurveyItemResponse response = new SurveyItemResponse(item);
            response.addLink("self", "/api/survey-items/" + item.getId());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "Get all survey items",
            description = "Retrieves the list of all survey items")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "List of survey items retrieved")
    })
    @GetMapping("/survey-items")
    public ResponseEntity<SurveyItemsListResponse> getSurveyItems() {
        List<SurveyItem> items = surveyService.getAllSurveyItems();
        SurveyItemsListResponse response = new SurveyItemsListResponse(items);
        response.addLink("self", "/api/survey-items");
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get survey item",
            description = "Retrieves a specific survey item by id")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Survey item retrieved"),
        @ApiResponse(responseCode = "404", description = "Survey item not found")
    })
    @GetMapping("/survey-items/{itemId}")
    public ResponseEntity<SurveyItemResponse> getSurveyItem(@PathVariable String itemId) {
        try {
            SurveyItem item = surveyService.getSurveyItem(itemId);
            SurveyItemResponse response = new SurveyItemResponse(item);
            response.addLink("self", "/api/survey-items/" + itemId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.internalServerError().build();
        }
    }
}

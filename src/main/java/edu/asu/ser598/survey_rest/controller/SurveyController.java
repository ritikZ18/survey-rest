package edu.asu.ser598.survey_rest.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;

import edu.asu.ser598.survey_rest.dto.*;
import edu.asu.ser598.survey_rest.model.*;
import edu.asu.ser598.survey_rest.service.SurveyService;

@RestController
@RequestMapping("/api")
@Tag(name="Survey API", description= "REST API for Survey Management System")
@CrossOrigin(origins = "*")
public class SurveyController {

    @Autowired
    private SurveyService surveyService; 

    // API 2 : create survey 
     @Operation(summary = "Create new survey", 
               description = "Creates new survey with name")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Survey created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping("/surveys")
    public ResponseEntity<SurveyResponse> createSurvey(@RequestBody CreateSurveyRequest request) {
        try {
            Survey survey = surveyService.createSurvey(request.getName());
            
            SurveyResponse response = new SurveyResponse(survey);
            response.addLink("self", "/api/surveys/" + survey.getId());
            response.addLink("items", "/api/surveys/" + survey.getId() + "/items");
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // API 3  : add survey item to survey 
    @Operation(summary = "Add survey item to survey", 
               description = "Adds existing survey item survey")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Item added successfully"),
        @ApiResponse(responseCode = "404", description = "Survey or item not found"),
        @ApiResponse(responseCode = "400", description = "Invalid state or maximum items reached")
    })
    @PutMapping("/surveys/{surveyId}/items/{itemId}")
    public ResponseEntity<SurveyResponse> addItemToSurvey(
            @PathVariable String surveyId,
            @PathVariable String itemId) {
        try {
            Survey survey = surveyService.addItemToSurvey(surveyId, itemId);
            
            SurveyResponse response = new SurveyResponse(survey);
            response.addLink("self", "/api/surveys/" + survey.getId());
            response.addLink("items", "/api/surveys/" + survey.getId() + "/items");
            
            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().build();
        }
    }

    // API 4 : get all surveys 
    @Operation(summary = "Get all surveys", 
               description = "Retrieves the list of all surveys")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "List of surveys retrieved")
    })
    @GetMapping("/surveys")
    public ResponseEntity<SurveyListResponse> getAllSurveys() {
        List<Survey> surveys = surveyService.getAllSurveys();
        
        SurveyListResponse response = new SurveyListResponse(surveys);
        response.addLink("self", "/api/surveys");
        
        return ResponseEntity.ok(response);
    }

    // API 5 : gget particular survey witjj its item 
    @Operation(summary = "Get survey with items", 
               description = "Retrieves specific survey and all survey items")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Survey retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Survey not found")
    })
    @GetMapping("/surveys/{surveyId}")
    public ResponseEntity<SurveyWithItemsResponse> getSurveyWithItems(@PathVariable String surveyId) {
        try {
            SurveyWithItemsResponse response = surveyService.getSurveyWithItems(surveyId);
            response.addLink("self", "/api/surveys/" + surveyId);
            response.addLink("instances", "/api/surveys/" + surveyId + "/instances");
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "Get survey items by survey",
               description = "Retrieves survey items for a specific survey")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Survey items retrieved"),
        @ApiResponse(responseCode = "404", description = "Survey not found")
    })
    @GetMapping("/surveys/{surveyId}/items")
    public ResponseEntity<SurveyItemsListResponse> getSurveyItemsForSurvey(
            @PathVariable String surveyId) {
        try {
            List<SurveyItem> items = surveyService.getSurveyItemsForSurvey(surveyId);
            SurveyItemsListResponse response = new SurveyItemsListResponse(items);
            response.addLink("self", "/api/surveys/" + surveyId + "/items");
            response.addLink("survey", "/api/surveys/" + surveyId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "Get survey instances by survey",
               description = "Retrieves survey instances for a specific survey")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Survey instances retrieved"),
        @ApiResponse(responseCode = "404", description = "Survey not found")
    })
    @GetMapping("/surveys/{surveyId}/instances")
    public ResponseEntity<SurveyInstancesListResponse> getSurveyInstancesBySurvey(
            @PathVariable String surveyId) {
        try {
            List<SurveyInstance> instances = surveyService.getSurveyInstancesBySurvey(surveyId);
            SurveyInstancesListResponse response = new SurveyInstancesListResponse(instances);
            response.addLink("self", "/api/surveys/" + surveyId + "/instances");
            response.addLink("survey", "/api/surveys/" + surveyId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.internalServerError().build();
        }
    }

    // API 6 : create survey instances 
    @Operation(summary = "Create survey instance", 
               description = "Creates new instance of survey for user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Survey instance created"),
        @ApiResponse(responseCode = "404", description = "Survey not found"),
        @ApiResponse(responseCode = "400", description = "Survey not in COMPLETED state")
    })
    @PostMapping("/survey-instances")
    public ResponseEntity<SurveyInstanceResponse> createSurveyInstance(
            @RequestBody CreateSurveyInstanceRequest request) {
        try {
            SurveyInstanceResponse response = surveyService.createSurveyInstance(
                request.getSurveyId(),
                request.getUserName()
            );
            
            response.addLink("self", "/api/survey-instances/" + response.getId());
            response.addLink("survey", "/api/surveys/" + request.getSurveyId());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().build();
        }
    }

    // API 7 : answer survey item instance
    @Operation(summary = "Answer survey item", 
               description = "Submit answer for survey item instance")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Answer submitted successfully"),
        @ApiResponse(responseCode = "404", description = "Instance or item not found"),
        @ApiResponse(responseCode = "400", description = "Invalid answer or state")
    })
    @PutMapping("/survey-instances/{instanceId}/items/{itemInstanceId}/answer")
    public ResponseEntity<SurveyItemInstanceResponse> answerItem(
            @PathVariable String instanceId,
            @PathVariable String itemInstanceId,
            @RequestBody AnswerRequest request) {
        try {
            SurveyItemInstance itemInstance = surveyService.answerSurveyItem(
                instanceId,
                itemInstanceId,
                request.getAnswerChoice()
            );
            
            SurveyItemInstanceResponse response = new SurveyItemInstanceResponse(itemInstance);
            response.addLink("self", "/api/survey-instances/" + instanceId + 
                           "/items/" + itemInstanceId);
            response.addLink("survey-instance", "/api/survey-instances/" + instanceId);
            
            return ResponseEntity.ok(response);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().build();
        }
    }


    // API 8 : get survye instances by state 
    @Operation(summary = "Get survey instances", 
               description = "Retrieves survey instances, filtered by state")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "List of survey instances"),
        @ApiResponse(responseCode = "400", description = "Invalid state parameter")
    })
    @GetMapping("/survey-instances")
    public ResponseEntity<SurveyInstancesListResponse> getSurveyInstances(
            @RequestParam(required = false) String state) {
        try {
            List<SurveyInstance> instances;
            
            if (state != null && !state.isEmpty()) {
                SurveyInstance.State stateEnum = SurveyInstance.State.valueOf(state.toUpperCase());
                instances = surveyService.getSurveyInstancesByState(stateEnum);
            } else {
                instances = surveyService.getAllSurveyInstances();
            }
            
            SurveyInstancesListResponse response = new SurveyInstancesListResponse(instances);
            response.addLink("self", "/api/survey-instances" + (state != null ? "?state=" + state : ""));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // API 9 : get particular survey instance with items 
    @Operation(summary = "Get survey instance with items", 
               description = "Retrieves specific survey instance with all item instances")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Survey instance retrieved"),
        @ApiResponse(responseCode = "404", description = "Survey instance not found")
    })
    @GetMapping("/survey-instances/{instanceId}")
    public ResponseEntity<SurveyInstanceWithItemsResponse> getSurveyInstanceWithItems(
            @PathVariable String instanceId) {
        try {
            SurveyInstanceWithItemsResponse response = 
                surveyService.getSurveyInstanceWithItems(instanceId);
            
            response.addLink("self", "/api/survey-instances/" + instanceId);
            response.addLink("survey", "/api/surveys/" + response.getSurveyId());
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.internalServerError().build();
        }
    }
    

    // API 10 : deleting survey 
    @Operation(summary = "Delete a survey", 
               description = "Marks survey deleted (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Survey deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Survey not found")
    })
    @DeleteMapping("/surveys/{surveyId}")
    public ResponseEntity<Map<String, String>> deleteSurvey(@PathVariable String surveyId) {
        try {
            surveyService.deleteSurvey(surveyId);
            
            Map<String, String> response = Map.of(
                "message", "Survey deleted successfully",
                "surveyId", surveyId
            );
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.internalServerError().build();
        }
    }

    // API 11 : mark survey completed allowing instances to created 
     @Operation(summary = "Complete survey authoring", 
               description = "Marks survey completed, allowing instances to created")
    @PutMapping("/surveys/{surveyId}/complete")
    public ResponseEntity<SurveyResponse> completeSurvey(@PathVariable String surveyId) {
        try {
            Survey survey = surveyService.completeSurvey(surveyId);
            
            SurveyResponse response = new SurveyResponse(survey);
            response.addLink("self", "/api/surveys/" + survey.getId());
            response.addLink("create-instance", "/api/survey-instances");
            
            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().build();
        }
    }



    
}

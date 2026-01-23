package edu.asu.ser598.survey_rest.v2.controller;

import edu.asu.ser598.survey_rest.v2.dto.AddQuestionRequestV2;
import edu.asu.ser598.survey_rest.v2.dto.CreateSurveyRequestV2;
import edu.asu.ser598.survey_rest.v2.dto.SurveyDetailResponseV2;
import edu.asu.ser598.survey_rest.v2.dto.SurveyResponseV2;
import edu.asu.ser598.survey_rest.v2.service.SurveyV2Service;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v2/surveys")
@Profile("v2")
public class SurveyAdminController {

    private final SurveyV2Service service;

    public SurveyAdminController(SurveyV2Service service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<SurveyResponseV2> createSurvey(@RequestBody CreateSurveyRequestV2 request,
                                                         Authentication authentication) {
        return ResponseEntity.ok(service.createSurvey(authentication.getName(), request));
    }

    @PostMapping("/{surveyId}/questions")
    public ResponseEntity<SurveyDetailResponseV2> addQuestion(@PathVariable String surveyId,
                                                              @RequestBody AddQuestionRequestV2 request,
                                                              Authentication authentication) {
        return ResponseEntity.ok(service.addQuestion(authentication.getName(), surveyId, request));
    }

    @GetMapping("/{surveyId}")
    public ResponseEntity<SurveyDetailResponseV2> getSurvey(@PathVariable String surveyId,
                                                            Authentication authentication) {
        return ResponseEntity.ok(service.getSurveyDetail(authentication.getName(), surveyId));
    }
}

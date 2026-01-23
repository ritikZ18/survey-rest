package edu.asu.ser598.survey_rest.v2.controller;

import edu.asu.ser598.survey_rest.v2.dto.AnswerQuestionRequestV2;
import edu.asu.ser598.survey_rest.v2.dto.AnswerResultResponseV2;
import edu.asu.ser598.survey_rest.v2.dto.StudentSessionResponse;
import edu.asu.ser598.survey_rest.v2.service.SurveyV2Service;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v2/student")
@Profile("v2")
public class StudentController {

    private final SurveyV2Service service;

    public StudentController(SurveyV2Service service) {
        this.service = service;
    }

    @GetMapping("/session")
    public ResponseEntity<StudentSessionResponse> getSession(Authentication authentication) {
        return ResponseEntity.ok(service.getStudentSession(authentication.getName()));
    }

    @PutMapping("/answers/{questionId}")
    public ResponseEntity<AnswerResultResponseV2> answer(@PathVariable String questionId,
                                                         @RequestBody AnswerQuestionRequestV2 request,
                                                         Authentication authentication) {
        return ResponseEntity.ok(service.answerQuestion(authentication.getName(), questionId, request));
    }
}

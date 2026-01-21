package edu.asu.ser598.survey_rest.v2.controller;

import edu.asu.ser598.survey_rest.v2.dto.AdminAuthRequest;
import edu.asu.ser598.survey_rest.v2.dto.AuthResponse;
import edu.asu.ser598.survey_rest.v2.service.SurveyV2Service;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v2/admin")
@Profile("v2")
public class AdminAuthController {

    private final SurveyV2Service service;

    public AdminAuthController(SurveyV2Service service) {
        this.service = service;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AdminAuthRequest request) {
        return ResponseEntity.ok(service.registerTeacher(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AdminAuthRequest request) {
        return ResponseEntity.ok(service.loginTeacher(request));
    }
}

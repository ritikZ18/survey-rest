package edu.asu.ser598.survey_rest.v2.controller;

import edu.asu.ser598.survey_rest.v2.dto.CreateSessionRequestV2;
import edu.asu.ser598.survey_rest.v2.dto.JoinSessionRequest;
import edu.asu.ser598.survey_rest.v2.dto.JoinSessionResponse;
import edu.asu.ser598.survey_rest.v2.dto.ParticipantSummaryResponse;
import edu.asu.ser598.survey_rest.v2.dto.SessionResponseV2;
import edu.asu.ser598.survey_rest.v2.service.SurveyV2Service;
import java.util.List;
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
@RequestMapping("/api/v2/sessions")
@Profile("v2")
public class SessionController {

    private final SurveyV2Service service;

    public SessionController(SurveyV2Service service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<SessionResponseV2> createSession(@RequestBody CreateSessionRequestV2 request,
                                                           Authentication authentication) {
        return ResponseEntity.ok(service.createSession(authentication.getName(), request));
    }

    @GetMapping("/{sessionId}/participants")
    public ResponseEntity<List<ParticipantSummaryResponse>> participants(@PathVariable String sessionId,
                                                                          Authentication authentication) {
        return ResponseEntity.ok(service.getParticipants(authentication.getName(), sessionId));
    }

    @PostMapping("/join")
    public ResponseEntity<JoinSessionResponse> join(@RequestBody JoinSessionRequest request) {
        return ResponseEntity.ok(service.joinSession(request));
    }
}

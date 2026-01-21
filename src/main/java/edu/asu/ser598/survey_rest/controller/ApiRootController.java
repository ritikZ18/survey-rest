package edu.asu.ser598.survey_rest.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiRootController {

    @GetMapping
    public Map<String, String> root() {
        return Map.of(
                "message", "Survey API is running",
                "docs", "/swagger-ui.html",
                "ui", "/",
                "base", "/api",
                "stats", "/api/stats"
        );
    }
}

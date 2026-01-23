package edu.asu.ser598.survey_rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import edu.asu.ser598.survey_rest.v2.security.JwtService;
import io.jsonwebtoken.Claims;
import java.util.Map;
import org.junit.jupiter.api.Test;

class JwtServiceTests {

    @Test
    void generatesAndParsesToken() {
        JwtService jwtService = new JwtService(
            "test-secret-test-secret-test-secret-test-secret",
            10
        );

        String token = jwtService.generateToken("user-1", "TEACHER", Map.of("email", "demo@school.edu"));
        assertNotNull(token);

        Claims claims = jwtService.parseToken(token);
        assertEquals("user-1", claims.getSubject());
        assertEquals("TEACHER", claims.get("role"));
        assertEquals("demo@school.edu", claims.get("email"));
    }
}

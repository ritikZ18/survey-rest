package edu.asu.ser598.survey_rest.v2.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import edu.asu.ser598.survey_rest.v2.model.SurveySession;

@Profile("v2")
public interface SurveySessionRepository extends JpaRepository<SurveySession, String> {
    Optional<SurveySession> findByJoinCode(String joinCode);
    List<SurveySession> findByTeacherId(String teacherId);
}

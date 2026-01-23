package edu.asu.ser598.survey_rest.v2.repository;

import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import edu.asu.ser598.survey_rest.v2.model.SurveyQuestion;

@Profile("v2")
public interface SurveyQuestionRepository extends JpaRepository<SurveyQuestion, String> {
    List<SurveyQuestion> findBySurveyId(String surveyId);
}

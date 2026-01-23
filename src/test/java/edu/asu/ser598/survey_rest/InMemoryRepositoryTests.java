package edu.asu.ser598.survey_rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.asu.ser598.survey_rest.model.Survey;
import edu.asu.ser598.survey_rest.model.SurveyInstance;
import edu.asu.ser598.survey_rest.model.SurveyItem;
import edu.asu.ser598.survey_rest.model.SurveyItemInstance;
import edu.asu.ser598.survey_rest.repository.InMemoryRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

class InMemoryRepositoryTests {

    @Test
    void repositoryStoresAndRetrievesEntities() {
        InMemoryRepository repository = new InMemoryRepository();

        SurveyItem item = new SurveyItem("Q1", List.of("A", "B"), 0);
        repository.saveSurveyItem(item);
        assertEquals(1, repository.getAllSurveyItems().size());
        assertTrue(repository.getSurveyItem(item.getId()).isPresent());

        Survey survey = new Survey("Survey");
        repository.saveSurvey(survey);
        assertTrue(repository.getSurvey(survey.getId()).isPresent());

        SurveyInstance instance = new SurveyInstance(survey.getId(), "Ada", List.of("i1", "i2"));
        repository.saveSurveyInstance(instance);
        assertEquals(1, repository.getSurveyInstancesBySurvey(survey.getId()).size());

        SurveyItemInstance itemInstance = new SurveyItemInstance(item, instance.getId());
        repository.saveSurveyItemInstance(itemInstance);
        assertTrue(repository.getSurveyItemInstance(itemInstance.getId()).isPresent());
        assertTrue(repository.getSurveyItemInstancesBySurveyInstance(instance.getId()).isPresent());

        repository.deleteSurvey(survey.getId());
        assertEquals(Survey.State.DELETED, repository.getSurvey(survey.getId()).orElseThrow().getState());
    }
}

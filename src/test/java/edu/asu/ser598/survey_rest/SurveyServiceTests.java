package edu.asu.ser598.survey_rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import edu.asu.ser598.survey_rest.dto.SurveyInstanceResponse;
import edu.asu.ser598.survey_rest.model.Survey;
import edu.asu.ser598.survey_rest.model.SurveyInstance;
import edu.asu.ser598.survey_rest.model.SurveyItem;
import edu.asu.ser598.survey_rest.repository.InMemoryRepository;
import edu.asu.ser598.survey_rest.service.SurveyService;

@SpringBootTest
class SurveyServiceTests {

    @Autowired
    private SurveyService surveyService;

    @Autowired
    private InMemoryRepository repository;

    @BeforeEach
    void setup() {
        repository.clearAll();
    }

    @Test
    void createSurveyItemStoresItem() {
        SurveyItem item = surveyService.createSurveyItem("Capital of France?", List.of("London", "Paris"), 1);
        assertNotNull(item.getId());
        assertEquals(1, repository.getAllSurveyItems().size());
    }

    @Test
    void getSurveyItemsForSurveyReturnsItems() {
        SurveyItem item = surveyService.createSurveyItem("Planet?", List.of("Mars", "Venus"), 0);
        Survey survey = surveyService.createSurvey("Science");
        surveyService.addItemToSurvey(survey.getId(), item.getId());

        List<SurveyItem> items = surveyService.getSurveyItemsForSurvey(survey.getId());
        assertEquals(1, items.size());
        assertEquals(item.getId(), items.get(0).getId());
    }

    @Test
    void surveyInstanceLifecycleTracksProgressAndScore() {
        SurveyItem item1 = surveyService.createSurveyItem("Q1", List.of("A", "B"), 0);
        SurveyItem item2 = surveyService.createSurveyItem("Q2", List.of("A", "B"), 1);

        Survey survey = surveyService.createSurvey("Flow");
        surveyService.addItemToSurvey(survey.getId(), item1.getId());
        surveyService.addItemToSurvey(survey.getId(), item2.getId());
        surveyService.completeSurvey(survey.getId());

        SurveyInstanceResponse instanceResponse = surveyService.createSurveyInstance(survey.getId(), "Ada");
        SurveyInstance instance = repository.getSurveyInstance(instanceResponse.getId()).orElseThrow();

        List<String> itemInstanceIds = instance.getSurveyItemInstanceIds();
        surveyService.answerSurveyItem(instance.getId(), itemInstanceIds.get(0), 0);
        SurveyInstance inProgress = repository.getSurveyInstance(instance.getId()).orElseThrow();
        assertEquals(SurveyInstance.State.IN_PROGRESS, inProgress.getState());

        surveyService.answerSurveyItem(instance.getId(), itemInstanceIds.get(1), 0);
        SurveyInstance completed = repository.getSurveyInstance(instance.getId()).orElseThrow();
        assertEquals(SurveyInstance.State.COMPLETED, completed.getState());
        assertEquals(1, completed.getScore());
    }
}

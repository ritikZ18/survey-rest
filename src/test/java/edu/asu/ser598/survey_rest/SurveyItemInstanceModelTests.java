package edu.asu.ser598.survey_rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.asu.ser598.survey_rest.model.SurveyItem;
import edu.asu.ser598.survey_rest.model.SurveyItemInstance;
import java.util.List;
import org.junit.jupiter.api.Test;

class SurveyItemInstanceModelTests {

    @Test
    void answerTracksCorrectnessAndState() {
        SurveyItem item = new SurveyItem("Q1", List.of("A", "B"), 1);
        SurveyItemInstance instance = new SurveyItemInstance(item, "survey-instance");

        instance.answer(1);
        assertEquals(SurveyItemInstance.State.COMPLETED, instance.getState());
        assertEquals(true, instance.getIsCorrect());

        assertThrows(IllegalStateException.class, () -> instance.answer(1));
    }

    @Test
    void answerRejectsInvalidChoicesAndCompletedSurvey() {
        SurveyItem item = new SurveyItem("Q2", List.of("A", "B"), 0);
        SurveyItemInstance instance = new SurveyItemInstance(item, "survey-instance");

        assertThrows(IllegalArgumentException.class, () -> instance.answer(3));

        SurveyItemInstance locked = new SurveyItemInstance(item, "survey-instance");
        locked.setSurveyInstanceCompleted();
        assertThrows(IllegalStateException.class, () -> locked.answer(0));
    }
}

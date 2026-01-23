package edu.asu.ser598.survey_rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.asu.ser598.survey_rest.model.Survey;
import java.util.List;
import org.junit.jupiter.api.Test;

class SurveyModelTests {

    @Test
    void addSurveyItemEnforcesMaxAndState() {
        Survey survey = new Survey("Test");
        for (int i = 0; i < 5; i++) {
            survey.addSurveyItem("item-" + i);
        }
        assertEquals(5, survey.getSurveyItemIds().size());
        assertThrows(IllegalArgumentException.class, () -> survey.addSurveyItem("item-6"));

        survey.complete();
        assertThrows(IllegalStateException.class, () -> survey.addSurveyItem("late-item"));
    }

    @Test
    void completeRejectsDeletedOrAlreadyCompleted() {
        Survey deleted = new Survey("Deleted");
        deleted.delete();
        assertThrows(IllegalArgumentException.class, deleted::complete);

        Survey completed = new Survey("Completed");
        completed.complete();
        assertThrows(IllegalArgumentException.class, completed::complete);
    }

    @Test
    void canStartInstanceOnlyWhenCompleted() {
        Survey survey = new Survey("Flow");
        assertEquals(false, survey.canStartInstance());
        survey.complete();
        assertEquals(true, survey.canStartInstance());
    }
}

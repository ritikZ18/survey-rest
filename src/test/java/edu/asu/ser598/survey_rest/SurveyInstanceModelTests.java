package edu.asu.ser598.survey_rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.asu.ser598.survey_rest.model.SurveyInstance;
import java.util.List;
import org.junit.jupiter.api.Test;

class SurveyInstanceModelTests {

    @Test
    void updateProgressAndCompleteFlow() {
        SurveyInstance instance = new SurveyInstance("survey-1", "Ada", List.of("i1", "i2"));
        instance.updateProgress(1);
        assertEquals(SurveyInstance.State.IN_PROGRESS, instance.getState());

        instance.complete(2);
        assertEquals(SurveyInstance.State.COMPLETED, instance.getState());
        assertEquals(2, instance.getScore());
        assertNotNull(instance.getCompletedAt());

        assertThrows(IllegalArgumentException.class, () -> instance.updateProgress(1));
        assertThrows(IllegalArgumentException.class, () -> instance.complete(1));
    }
}

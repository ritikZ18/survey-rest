package edu.asu.ser598.survey_rest.v2.repository;

import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import edu.asu.ser598.survey_rest.v2.model.ParticipantAnswer;

@Profile("v2")
public interface ParticipantAnswerRepository extends JpaRepository<ParticipantAnswer, String> {
    Optional<ParticipantAnswer> findByParticipantIdAndQuestionId(String participantId, String questionId);
    long countByParticipantId(String participantId);
}

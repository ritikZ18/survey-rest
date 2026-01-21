package edu.asu.ser598.survey_rest.v2.repository;

import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import edu.asu.ser598.survey_rest.v2.model.Teacher;

@Profile("v2")
public interface TeacherRepository extends JpaRepository<Teacher, String> {
    Optional<Teacher> findByEmail(String email);
}

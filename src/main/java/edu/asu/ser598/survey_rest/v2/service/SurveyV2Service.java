package edu.asu.ser598.survey_rest.v2.service;

import edu.asu.ser598.survey_rest.v2.dto.AddQuestionRequestV2;
import edu.asu.ser598.survey_rest.v2.dto.AdminAuthRequest;
import edu.asu.ser598.survey_rest.v2.dto.AnswerQuestionRequestV2;
import edu.asu.ser598.survey_rest.v2.dto.AnswerResultResponseV2;
import edu.asu.ser598.survey_rest.v2.dto.AuthResponse;
import edu.asu.ser598.survey_rest.v2.dto.CreateSessionRequestV2;
import edu.asu.ser598.survey_rest.v2.dto.CreateSurveyRequestV2;
import edu.asu.ser598.survey_rest.v2.dto.JoinSessionRequest;
import edu.asu.ser598.survey_rest.v2.dto.JoinSessionResponse;
import edu.asu.ser598.survey_rest.v2.dto.ParticipantSummaryResponse;
import edu.asu.ser598.survey_rest.v2.dto.SessionResponseV2;
import edu.asu.ser598.survey_rest.v2.dto.StudentQuestionResponse;
import edu.asu.ser598.survey_rest.v2.dto.StudentSessionResponse;
import edu.asu.ser598.survey_rest.v2.dto.SurveyDetailResponseV2;
import edu.asu.ser598.survey_rest.v2.dto.SurveyQuestionResponseV2;
import edu.asu.ser598.survey_rest.v2.dto.SurveyResponseV2;
import edu.asu.ser598.survey_rest.v2.model.Participant;
import edu.asu.ser598.survey_rest.v2.model.ParticipantAnswer;
import edu.asu.ser598.survey_rest.v2.model.SurveyQuestion;
import edu.asu.ser598.survey_rest.v2.model.SurveySession;
import edu.asu.ser598.survey_rest.v2.model.SurveyTemplate;
import edu.asu.ser598.survey_rest.v2.model.Teacher;
import edu.asu.ser598.survey_rest.v2.repository.ParticipantAnswerRepository;
import edu.asu.ser598.survey_rest.v2.repository.ParticipantRepository;
import edu.asu.ser598.survey_rest.v2.repository.SurveyQuestionRepository;
import edu.asu.ser598.survey_rest.v2.repository.SurveySessionRepository;
import edu.asu.ser598.survey_rest.v2.repository.SurveyTemplateRepository;
import edu.asu.ser598.survey_rest.v2.repository.TeacherRepository;
import edu.asu.ser598.survey_rest.v2.security.JwtService;
import java.security.SecureRandom;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("v2")
public class SurveyV2Service {

    private final TeacherRepository teacherRepository;
    private final SurveyTemplateRepository surveyRepository;
    private final SurveyQuestionRepository questionRepository;
    private final SurveySessionRepository sessionRepository;
    private final ParticipantRepository participantRepository;
    private final ParticipantAnswerRepository answerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SecureRandom random = new SecureRandom();

    public SurveyV2Service(TeacherRepository teacherRepository,
                           SurveyTemplateRepository surveyRepository,
                           SurveyQuestionRepository questionRepository,
                           SurveySessionRepository sessionRepository,
                           ParticipantRepository participantRepository,
                           ParticipantAnswerRepository answerRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.teacherRepository = teacherRepository;
        this.surveyRepository = surveyRepository;
        this.questionRepository = questionRepository;
        this.sessionRepository = sessionRepository;
        this.participantRepository = participantRepository;
        this.answerRepository = answerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse registerTeacher(AdminAuthRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email required");
        }
        if (teacherRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already in use");
        }
        String hash = passwordEncoder.encode(request.getPassword());
        Teacher teacher = new Teacher(request.getName(), request.getEmail(), hash);
        teacherRepository.save(teacher);
        String token = jwtService.generateToken(teacher.getId(), "TEACHER", Map.of("email", teacher.getEmail()));
        return new AuthResponse(token, "TEACHER", teacher.getId());
    }

    public AuthResponse loginTeacher(AdminAuthRequest request) {
        Teacher teacher = teacherRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(request.getPassword(), teacher.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        String token = jwtService.generateToken(teacher.getId(), "TEACHER", Map.of("email", teacher.getEmail()));
        return new AuthResponse(token, "TEACHER", teacher.getId());
    }

    public SurveyResponseV2 createSurvey(String teacherId, CreateSurveyRequestV2 request) {
        Teacher teacher = teacherRepository.findById(teacherId)
            .orElseThrow(() -> new IllegalArgumentException("Teacher not found"));
        SurveyTemplate survey = new SurveyTemplate(request.getTitle(), request.getDescription(), teacher);
        surveyRepository.save(survey);
        return new SurveyResponseV2(survey.getId(), survey.getTitle(), survey.getDescription(),
            survey.getQuestions().size(), survey.getCreatedAt());
    }

    public SurveyDetailResponseV2 addQuestion(String teacherId, String surveyId, AddQuestionRequestV2 request) {
        SurveyTemplate survey = getTeacherSurvey(teacherId, surveyId);
        if (request.getPossibleAnswers() == null || request.getPossibleAnswers().isEmpty()) {
            throw new IllegalArgumentException("Possible answers required");
        }
        if (request.getCorrectAnswer() < 0 || request.getCorrectAnswer() >= request.getPossibleAnswers().size()) {
            throw new IllegalArgumentException("Correct answer index out of range");
        }
        SurveyQuestion question = new SurveyQuestion(survey, request.getQuestionStem(),
            request.getPossibleAnswers(), request.getCorrectAnswer());
        questionRepository.save(question);
        return getSurveyDetail(teacherId, surveyId);
    }

    public SurveyDetailResponseV2 getSurveyDetail(String teacherId, String surveyId) {
        SurveyTemplate survey = getTeacherSurvey(teacherId, surveyId);
        List<SurveyQuestionResponseV2> questions = questionRepository.findBySurveyId(surveyId).stream()
            .map(q -> new SurveyQuestionResponseV2(q.getId(), q.getQuestionStem(), q.getPossibleAnswers(), q.getCorrectAnswer()))
            .collect(Collectors.toList());
        return new SurveyDetailResponseV2(survey.getId(), survey.getTitle(), survey.getDescription(),
            survey.getCreatedAt(), questions);
    }

    public SessionResponseV2 createSession(String teacherId, CreateSessionRequestV2 request) {
        SurveyTemplate survey = getTeacherSurvey(teacherId, request.getSurveyId());
        String joinCode = generateJoinCode();
        while (sessionRepository.findByJoinCode(joinCode).isPresent()) {
            joinCode = generateJoinCode();
        }
        String passwordHash = passwordEncoder.encode(request.getJoinPassword());
        Teacher teacher = survey.getTeacher();
        SurveySession session = new SurveySession(survey, teacher, joinCode, passwordHash);
        sessionRepository.save(session);
        String joinUrl = "/api/v2/sessions/join?code=" + joinCode;
        return new SessionResponseV2(session.getId(), survey.getId(), joinCode, joinUrl, session.isActive(),
            session.getCreatedAt());
    }

    public List<ParticipantSummaryResponse> getParticipants(String teacherId, String sessionId) {
        SurveySession session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        if (!session.getTeacher().getId().equals(teacherId)) {
            throw new IllegalArgumentException("Access denied");
        }
        return participantRepository.findBySessionId(sessionId).stream()
            .map(p -> new ParticipantSummaryResponse(
                p.getId(),
                p.getStudentName(),
                p.getJoinedAt(),
                p.getAnsweredCount(),
                p.getScore(),
                p.getTotalQuestions(),
                p.getCompletedAt()
            ))
            .collect(Collectors.toList());
    }

    public JoinSessionResponse joinSession(JoinSessionRequest request) {
        SurveySession session = sessionRepository.findByJoinCode(request.getJoinCode())
            .orElseThrow(() -> new IllegalArgumentException("Invalid join code"));
        if (!session.isActive()) {
            throw new IllegalStateException("Session is closed");
        }
        if (!passwordEncoder.matches(request.getPassword(), session.getJoinPasswordHash())) {
            throw new IllegalArgumentException("Invalid join password");
        }
        SurveyTemplate survey = session.getSurvey();
        int totalQuestions = questionRepository.findBySurveyId(survey.getId()).size();
        Participant participant = new Participant(session, request.getStudentName(), totalQuestions);
        participantRepository.save(participant);
        String token = jwtService.generateToken(participant.getId(), "STUDENT",
            Map.of("sessionId", session.getId()));
        return new JoinSessionResponse(token, participant.getId(), session.getId(), survey.getTitle());
    }

    public StudentSessionResponse getStudentSession(String participantId) {
        Participant participant = participantRepository.findById(participantId)
            .orElseThrow(() -> new IllegalArgumentException("Participant not found"));
        SurveyTemplate survey = participant.getSession().getSurvey();
        List<StudentQuestionResponse> questions = questionRepository.findBySurveyId(survey.getId()).stream()
            .map(q -> new StudentQuestionResponse(q.getId(), q.getQuestionStem(), q.getPossibleAnswers()))
            .collect(Collectors.toList());
        return new StudentSessionResponse(
            participant.getId(),
            participant.getSession().getId(),
            survey.getTitle(),
            participant.getAnsweredCount(),
            participant.getTotalQuestions(),
            participant.getScore(),
            questions
        );
    }

    @Transactional
    public AnswerResultResponseV2 answerQuestion(String participantId, String questionId, AnswerQuestionRequestV2 request) {
        Participant participant = participantRepository.findById(participantId)
            .orElseThrow(() -> new IllegalArgumentException("Participant not found"));
        SurveyQuestion question = questionRepository.findById(questionId)
            .orElseThrow(() -> new IllegalArgumentException("Question not found"));
        if (!question.getSurvey().getId().equals(participant.getSession().getSurvey().getId())) {
            throw new IllegalArgumentException("Question does not belong to this session");
        }
        if (answerRepository.findByParticipantIdAndQuestionId(participantId, questionId).isPresent()) {
            throw new IllegalStateException("Question already answered");
        }
        boolean correct = request.getAnswerChoice() == question.getCorrectAnswer();
        ParticipantAnswer answer = new ParticipantAnswer(participant, question, request.getAnswerChoice(), correct);
        answerRepository.save(answer);
        participant.recordAnswer(correct);
        participantRepository.save(participant);
        return new AnswerResultResponseV2(
            question.getId(),
            request.getAnswerChoice(),
            correct,
            participant.getAnsweredCount(),
            participant.getTotalQuestions(),
            participant.getScore(),
            answer.getAnsweredAt()
        );
    }

    private SurveyTemplate getTeacherSurvey(String teacherId, String surveyId) {
        SurveyTemplate survey = surveyRepository.findById(surveyId)
            .orElseThrow(() -> new IllegalArgumentException("Survey not found"));
        if (!survey.getTeacher().getId().equals(teacherId)) {
            throw new IllegalArgumentException("Access denied");
        }
        return survey;
    }

    private String generateJoinCode() {
        int value = 100000 + random.nextInt(900000);
        return String.valueOf(value);
    }
}

INSERT INTO v2_teachers (id, name, email, password_hash, created_at)
VALUES ('demo-teacher-1', 'Demo Teacher', 'demo@school.edu', '{noop}demo1234', NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO v2_surveys (id, title, description, teacher_id, created_at)
VALUES ('demo-survey-1', 'Intro Quiz', 'Demo survey for V2 flow', 'demo-teacher-1', NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO v2_questions (id, survey_id, question_stem, correct_answer)
VALUES
  ('demo-question-1', 'demo-survey-1', 'What is 2 + 2?', 1),
  ('demo-question-2', 'demo-survey-1', 'Capital of Japan?', 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO v2_question_options (question_id, option_value)
VALUES
  ('demo-question-1', '3'),
  ('demo-question-1', '4'),
  ('demo-question-1', '5'),
  ('demo-question-2', 'Tokyo'),
  ('demo-question-2', 'Seoul'),
  ('demo-question-2', 'Beijing')
ON CONFLICT DO NOTHING;

INSERT INTO v2_sessions (id, survey_id, teacher_id, join_code, join_password_hash, active, created_at)
VALUES ('demo-session-1', 'demo-survey-1', 'demo-teacher-1', '123456', '{noop}classroom', TRUE, NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO v2_participants (id, session_id, student_name, joined_at, completed_at, answered_count, score, total_questions)
VALUES
  ('demo-participant-1', 'demo-session-1', 'Student One', NOW(), NOW(), 2, 2, 2),
  ('demo-participant-2', 'demo-session-1', 'Student Two', NOW(), NOW(), 2, 1, 2),
  ('demo-participant-3', 'demo-session-1', 'Student Three', NOW(), NULL, 1, 1, 2),
  ('demo-participant-4', 'demo-session-1', 'Student Four', NOW(), NULL, 0, 0, 2),
  ('demo-participant-5', 'demo-session-1', 'Student Five', NOW(), NOW(), 2, 0, 2)
ON CONFLICT (id) DO NOTHING;

INSERT INTO v2_answers (id, participant_id, question_id, answer_choice, correct, answered_at)
VALUES
  ('demo-answer-1', 'demo-participant-1', 'demo-question-1', 1, TRUE, NOW()),
  ('demo-answer-2', 'demo-participant-1', 'demo-question-2', 0, TRUE, NOW()),
  ('demo-answer-3', 'demo-participant-2', 'demo-question-1', 0, FALSE, NOW()),
  ('demo-answer-4', 'demo-participant-2', 'demo-question-2', 0, TRUE, NOW()),
  ('demo-answer-5', 'demo-participant-3', 'demo-question-1', 1, TRUE, NOW()),
  ('demo-answer-6', 'demo-participant-5', 'demo-question-1', 0, FALSE, NOW()),
  ('demo-answer-7', 'demo-participant-5', 'demo-question-2', 2, FALSE, NOW())
ON CONFLICT (id) DO NOTHING;

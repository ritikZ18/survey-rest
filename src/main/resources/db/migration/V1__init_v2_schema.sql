CREATE TABLE IF NOT EXISTS v2_teachers (
  id VARCHAR(36) PRIMARY KEY,
  name VARCHAR(255),
  email VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255),
  created_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS v2_surveys (
  id VARCHAR(36) PRIMARY KEY,
  title VARCHAR(255),
  description TEXT,
  teacher_id VARCHAR(36) NOT NULL REFERENCES v2_teachers(id),
  created_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS v2_questions (
  id VARCHAR(36) PRIMARY KEY,
  survey_id VARCHAR(36) NOT NULL REFERENCES v2_surveys(id),
  question_stem TEXT,
  correct_answer INTEGER
);

CREATE TABLE IF NOT EXISTS v2_question_options (
  question_id VARCHAR(36) NOT NULL REFERENCES v2_questions(id),
  option_value TEXT,
  PRIMARY KEY (question_id, option_value)
);

CREATE TABLE IF NOT EXISTS v2_sessions (
  id VARCHAR(36) PRIMARY KEY,
  survey_id VARCHAR(36) NOT NULL REFERENCES v2_surveys(id),
  teacher_id VARCHAR(36) NOT NULL REFERENCES v2_teachers(id),
  join_code VARCHAR(32) NOT NULL UNIQUE,
  join_password_hash VARCHAR(255),
  active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS v2_participants (
  id VARCHAR(36) PRIMARY KEY,
  session_id VARCHAR(36) NOT NULL REFERENCES v2_sessions(id),
  student_name VARCHAR(255),
  joined_at TIMESTAMP,
  completed_at TIMESTAMP,
  answered_count INTEGER DEFAULT 0,
  score INTEGER DEFAULT 0,
  total_questions INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS v2_answers (
  id VARCHAR(36) PRIMARY KEY,
  participant_id VARCHAR(36) NOT NULL REFERENCES v2_participants(id),
  question_id VARCHAR(36) NOT NULL REFERENCES v2_questions(id),
  answer_choice INTEGER,
  correct BOOLEAN,
  answered_at TIMESTAMP,
  UNIQUE (participant_id, question_id)
);

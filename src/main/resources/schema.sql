-- Schema for the Java Quiz Application.
-- The database itself is created by DatabaseManager (CREATE DATABASE IF NOT EXISTS).
-- Table names are case-sensitive on Linux MySQL servers, so always use this exact casing.

CREATE TABLE IF NOT EXISTS Users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'STUDENT'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS Questions (
    question_id    INT AUTO_INCREMENT PRIMARY KEY,
    topic          VARCHAR(100) NOT NULL,
    question_text  VARCHAR(500) NOT NULL,
    option_a       VARCHAR(255) NOT NULL,
    option_b       VARCHAR(255) NOT NULL,
    option_c       VARCHAR(255) NOT NULL,
    option_d       VARCHAR(255) NOT NULL,
    correct_option CHAR(1)      NOT NULL,
    UNIQUE KEY uq_topic_question (topic, question_text)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS QuizResults (
    result_id                 INT AUTO_INCREMENT PRIMARY KEY,
    user_id                   INT          NOT NULL,
    attempt_date              DATETIME     NOT NULL,
    topic_name                VARCHAR(100) NOT NULL,
    total_questions_attempted INT          NOT NULL,
    correct_answers           INT          NOT NULL,
    wrong_answers             INT          NOT NULL,
    CONSTRAINT fk_results_user FOREIGN KEY (user_id) REFERENCES Users (user_id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

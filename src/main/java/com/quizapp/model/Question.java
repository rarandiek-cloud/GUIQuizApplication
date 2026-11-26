package com.quizapp.model;

import java.util.List;

/**
 * A single multiple-choice question with four options (A-D).
 */
public class Question {

    // Attributes
    private final int questionId;
    private final String topic;
    private final String questionText;

    private final String optionA;
    private final String optionB;
    private final String optionC;
    private final String optionD;

    private final char correctAnswer;

    // Constructor
    public Question(int questionId, String topic,
                    String questionText,
                    String optionA, String optionB,
                    String optionC, String optionD,
                    char correctAnswer) {

        if (topic == null || topic.isBlank()) {
            throw new IllegalArgumentException("Question topic must not be empty");
        }
        if (questionText == null || questionText.isBlank()) {
            throw new IllegalArgumentException("Question text must not be empty");
        }

        char answer = Character.toUpperCase(correctAnswer);
        if (answer < 'A' || answer > 'D') {
            throw new IllegalArgumentException(
                    "Correct answer must be A, B, C or D but was '" + correctAnswer + "'");
        }

        this.questionId = questionId;
        this.topic = topic;
        this.questionText = questionText;

        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;

        this.correctAnswer = answer;
    }

    /**
     * Compares the user's selected option with the correct answer.
     */
    public boolean isCorrect(char selectedOption) {
        return Character.toUpperCase(selectedOption) == correctAnswer;
    }

    /**
     * @return the four options in order A, B, C, D
     */
    public List<String> getOptions() {
        return List.of(optionA, optionB, optionC, optionD);
    }

    // Getters
    public int getQuestionId() {
        return questionId;
    }

    public String getTopic() {
        return topic;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getOptionA() {
        return optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public char getCorrectAnswer() {
        return correctAnswer;
    }
}

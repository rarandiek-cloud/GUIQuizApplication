
package com.quizapp.model;

public class Question {

    // Attributes
    private int questionId;
    private String topic;
    private String questionText;

    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;

    private char correctAnswer;

    // Constructor
    public Question(int questionId, String topic,
                    String questionText,
                    String optionA, String optionB,
                    String optionC, String optionD,
                    char correctAnswer) {

        this.questionId = questionId;
        this.topic = topic;
        this.questionText = questionText;

        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;

        this.correctAnswer = Character.toUpperCase(correctAnswer);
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

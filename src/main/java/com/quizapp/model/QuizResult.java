
package com.quizapp.model;

import java.time.LocalDateTime;

public class QuizResult {

    // Attributes
    private int resultId;
    private int userId;
    private LocalDateTime attemptDate;
    private String topicName;

    private int totalQuestionsAttempted;
    private int correctAnswers;
    private int wrongAnswers;

    // Constructor
    public QuizResult(int resultId, int userId,
                      LocalDateTime attemptDate,
                      String topicName,
                      int totalQuestionsAttempted,
                      int correctAnswers,
                      int wrongAnswers) {

        this.resultId = resultId;
        this.userId = userId;
        this.attemptDate = attemptDate;
        this.topicName = topicName;

        this.totalQuestionsAttempted = totalQuestionsAttempted;
        this.correctAnswers = correctAnswers;
        this.wrongAnswers = wrongAnswers;
    }

    // Getters
    public int getResultId() {
        return resultId;
    }

    public int getUserId() {
        return userId;
    }

    public LocalDateTime getAttemptDate() {
        return attemptDate;
    }

    public String getTopicName() {
        return topicName;
    }

    public int getTotalQuestionsAttempted() {
        return totalQuestionsAttempted;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getWrongAnswers() {
        return wrongAnswers;
    }

    // Calculate percentage
    public double getPercentage() {

        if (totalQuestionsAttempted == 0) {
            return 0;
        }

        return (double) correctAnswers / totalQuestionsAttempted * 100;
    }
}

package com.quizapp.util;

import com.quizapp.model.QuizResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Formats quiz results for the result screen and the exported report.
 */
public final class ResultFormatter {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ResultFormatter() {
    }

    /**
     * The result block in the format required by the project brief.
     */
    public static String summary(QuizResult r) {
        return "Quiz Completed!\n"
                + "Topic: " + r.getTopicName() + "\n"
                + "Total Questions: " + r.getTotalQuestionsAttempted() + "\n"
                + "Correct Answers: " + r.getCorrectAnswers() + "\n"
                + "Wrong Answers: " + r.getWrongAnswers() + "\n"
                + "Final Score: " + r.getCorrectAnswers() + " / " + r.getTotalQuestionsAttempted();
    }

    public static String historyHeader() {
        return String.format("%-17s  %-38s  %7s  %5s  %5s  %6s",
                "Date", "Topic", "Total", "Right", "Wrong", "Score");
    }

    public static String historyRow(QuizResult r) {
        return String.format("%-17s  %-38s  %7d  %5d  %5d  %5.1f%%",
                formatDate(r.getAttemptDate()), r.getTopicName(), r.getTotalQuestionsAttempted(),
                r.getCorrectAnswers(), r.getWrongAnswers(), r.getPercentage());
    }

    public static String formatDate(LocalDateTime dateTime) {
        return dateTime.format(DATE);
    }
}

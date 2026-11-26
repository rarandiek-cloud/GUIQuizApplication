package com.quizapp.service;

import com.quizapp.model.QuizResult;
import com.quizapp.model.User;
import com.quizapp.util.ResultFormatter;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Writes a plain-text performance report.
 */
public class TxtReportExporter implements ReportExporter {

    private static final DateTimeFormatter FILE_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Override
    public Path export(User user, QuizResult latest, List<QuizResult> history, Path directory)
            throws IOException {

        Files.createDirectories(directory);

        String fileName = String.format("%s_%s_%s.txt",
                safe(user.getUsername()), safe(latest.getTopicName()), LocalDateTime.now().format(FILE_STAMP));
        Path file = directory.resolve(fileName);

        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            out.write("JAVA QUIZ APPLICATION - PERFORMANCE REPORT");
            out.newLine();
            out.write("User: " + user.getName() + " (" + user.getUsername() + ")");
            out.newLine();
            out.write("Generated: " + ResultFormatter.formatDate(LocalDateTime.now()));
            out.newLine();
            out.newLine();

            out.write(ResultFormatter.summary(latest));
            out.newLine();
            out.write(String.format("Percentage: %.1f%%", latest.getPercentage()));
            out.newLine();
            out.newLine();

            out.write("Quiz history");
            out.newLine();
            out.write(ResultFormatter.historyHeader());
            out.newLine();
            for (QuizResult r : history) {
                out.write(ResultFormatter.historyRow(r));
                out.newLine();
            }
        }

        return file;
    }

    private static String safe(String text) {
        return text.replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_|_$", "");
    }
}

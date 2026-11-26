package com.quizapp.service;

import com.quizapp.model.QuizResult;
import com.quizapp.model.User;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Exports a quiz performance report to a file.
 */
public interface ReportExporter {

    /**
     * @param user      the user the report is for
     * @param latest    the quiz that was just completed
     * @param history   all of the user's results (may include {@code latest})
     * @param directory folder to write the report into
     * @return the path of the written file
     * @throws IOException if the file cannot be written
     */
    Path export(User user, QuizResult latest, List<QuizResult> history, Path directory) throws IOException;
}

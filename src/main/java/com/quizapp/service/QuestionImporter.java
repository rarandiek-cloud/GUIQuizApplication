package com.quizapp.service;

import com.quizapp.dao.QuestionDao;
import com.quizapp.db.DatabaseManager;
import com.quizapp.model.Question;
import com.quizapp.util.CSVReader;
import com.quizapp.util.CollectionUtils;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Reads the question bank CSV file and stores the questions in the Questions table.
 * Running it again does not create duplicates.
 */
public class QuestionImporter {

    private static final int MIN_QUESTIONS_PER_TOPIC = 10;

    private final DatabaseManager databaseManager;
    private final QuestionDao questionDao;

    public QuestionImporter(DatabaseManager databaseManager, QuestionDao questionDao) {
        this.databaseManager = databaseManager;
        this.questionDao = questionDao;
    }

    /**
     * Imports the questions in a single transaction.
     *
     * @param csvFile external CSV file; the bundled copy is used if it is missing
     * @return number of new questions inserted
     * @throws IOException  if the CSV file cannot be read
     * @throws SQLException if the database insert fails (the transaction is rolled back)
     */
    public int importQuestions(Path csvFile) throws IOException, SQLException {
        List<Question> questions = CSVReader.loadQuestionsWithFallback(csvFile);

        Map<String, List<Question>> byTopic = CollectionUtils.groupBy(questions, Question::getTopic);
        byTopic.forEach((topic, list) -> {
            System.out.printf("[QuestionImporter] %-40s %d questions%n", topic, list.size());
            if (list.size() < MIN_QUESTIONS_PER_TOPIC) {
                System.err.println("[QuestionImporter] Warning: topic '" + topic + "' has fewer than "
                        + MIN_QUESTIONS_PER_TOPIC + " questions");
            }
        });

        Connection conn = databaseManager.getConnection();
        boolean previousAutoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            int inserted = questionDao.saveAll(questions);
            conn.commit();
            System.out.println("[QuestionImporter] Inserted " + inserted + " new questions ("
                    + questionDao.count() + " in database).");
            return inserted;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(previousAutoCommit);
        }
    }
}

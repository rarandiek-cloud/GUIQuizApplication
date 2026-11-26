package com.quizapp.dao;

import com.quizapp.db.DatabaseManager;
import com.quizapp.model.QuizResult;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * Database access for the QuizResults table.
 */
public class QuizResultDao extends AbstractDao<QuizResult, Integer> {

    public QuizResultDao(DatabaseManager databaseManager) {
        super(databaseManager);
    }

    @Override
    protected String tableName() {
        return "QuizResults";
    }

    @Override
    protected String idColumn() {
        return "result_id";
    }

    @Override
    protected QuizResult mapRow(ResultSet rs) throws SQLException {
        return new QuizResult(
                rs.getInt("result_id"),
                rs.getInt("user_id"),
                rs.getTimestamp("attempt_date").toLocalDateTime(),
                rs.getString("topic_name"),
                rs.getInt("total_questions_attempted"),
                rs.getInt("correct_answers"),
                rs.getInt("wrong_answers"));
    }

    /**
     * Saves a completed quiz result and stores the generated id in it.
     */
    @Override
    public QuizResult save(QuizResult result) throws SQLException {
        int id = insertAndReturnKey(
                "INSERT INTO QuizResults (user_id, attempt_date, topic_name, total_questions_attempted, "
                        + "correct_answers, wrong_answers) VALUES (?, ?, ?, ?, ?, ?)",
                result.getUserId(),
                Timestamp.valueOf(result.getAttemptDate()),
                result.getTopicName(),
                result.getTotalQuestionsAttempted(),
                result.getCorrectAnswers(),
                result.getWrongAnswers());
        result.setResultId(id);
        return result;
    }

    /**
     * @return the user's results, newest first
     */
    public List<QuizResult> findByUserId(int userId) throws SQLException {
        return query("SELECT * FROM QuizResults WHERE user_id = ? ORDER BY attempt_date DESC, result_id DESC",
                this::mapRow, userId);
    }
}

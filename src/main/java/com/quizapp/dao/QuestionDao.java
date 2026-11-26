package com.quizapp.dao;

import com.quizapp.db.DatabaseManager;
import com.quizapp.model.Question;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Database access for the Questions table.
 */
public class QuestionDao extends AbstractDao<Question, Integer> {

    private static final String INSERT_SQL =
            "INSERT IGNORE INTO Questions "
                    + "(topic, question_text, option_a, option_b, option_c, option_d, correct_option) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    public QuestionDao(DatabaseManager databaseManager) {
        super(databaseManager);
    }

    @Override
    protected String tableName() {
        return "Questions";
    }

    @Override
    protected String idColumn() {
        return "question_id";
    }

    @Override
    protected Question mapRow(ResultSet rs) throws SQLException {
        return new Question(
                rs.getInt("question_id"),
                rs.getString("topic"),
                rs.getString("question_text"),
                rs.getString("option_a"),
                rs.getString("option_b"),
                rs.getString("option_c"),
                rs.getString("option_d"),
                rs.getString("correct_option").charAt(0));
    }

    @Override
    public Question save(Question q) throws SQLException {
        int id = insertAndReturnKey(INSERT_SQL, params(q));
        return new Question(id, q.getTopic(), q.getQuestionText(), q.getOptionA(), q.getOptionB(),
                q.getOptionC(), q.getOptionD(), q.getCorrectAnswer());
    }

    /**
     * Inserts many questions with one JDBC batch. Questions that already exist
     * (same topic and text) are skipped. Transaction handling is left to the caller.
     *
     * @return number of rows actually inserted
     */
    public int saveAll(List<Question> questions) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(INSERT_SQL)) {
            for (Question q : questions) {
                bind(ps, params(q));
                ps.addBatch();
            }
            int inserted = 0;
            for (int count : ps.executeBatch()) {
                if (count > 0) {
                    inserted += count;
                }
            }
            return inserted;
        }
    }

    public List<Question> findByTopic(String topic) throws SQLException {
        return query("SELECT * FROM Questions WHERE topic = ? ORDER BY question_id", this::mapRow, topic);
    }

    /**
     * @return the distinct topics in the order they were imported
     */
    public List<String> findTopics() throws SQLException {
        return query("SELECT topic FROM Questions GROUP BY topic ORDER BY MIN(question_id)",
                rs -> rs.getString("topic"));
    }

    public int count() throws SQLException {
        return queryOne("SELECT COUNT(*) AS n FROM Questions", rs -> rs.getInt("n")).orElse(0);
    }

    private static Object[] params(Question q) {
        return new Object[]{
                q.getTopic(), q.getQuestionText(), q.getOptionA(), q.getOptionB(),
                q.getOptionC(), q.getOptionD(), String.valueOf(q.getCorrectAnswer())
        };
    }
}

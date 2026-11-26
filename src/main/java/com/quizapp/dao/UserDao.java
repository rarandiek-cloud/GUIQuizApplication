package com.quizapp.dao;

import com.quizapp.db.DatabaseManager;
import com.quizapp.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Database access for the Users table.
 */
public class UserDao extends AbstractDao<User, Integer> {

    public UserDao(DatabaseManager databaseManager) {
        super(databaseManager);
    }

    @Override
    protected String tableName() {
        return "Users";
    }

    @Override
    protected String idColumn() {
        return "user_id";
    }

    @Override
    protected User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("name"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("role"));
    }

    /**
     * Inserts a new user.
     */
    @Override
    public User save(User user) throws SQLException {
        int id = insertAndReturnKey(
                "INSERT INTO Users (name, username, password_hash, role) VALUES (?, ?, ?, ?)",
                user.getName(), user.getUsername(), user.getPasswordHash(), user.getRole());
        return new User(id, user.getName(), user.getUsername(), user.getPasswordHash(), user.getRole());
    }

    public Optional<User> findByUsername(String username) throws SQLException {
        return queryOne("SELECT * FROM Users WHERE username = ?", this::mapRow, username);
    }
}

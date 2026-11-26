package com.quizapp.service;

import com.quizapp.dao.UserDao;
import com.quizapp.model.User;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Optional;

/**
 * User registration and login.
 */
public class AuthService {

    public static final String DEFAULT_ROLE = "STUDENT";
    private static final int MIN_PASSWORD_LENGTH = 4;

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Registers a new user.
     *
     * @throws IllegalArgumentException if a field is invalid or the username is already taken
     * @throws SQLException             if the database insert fails
     */
    public User register(String name, String username, String password) throws SQLException {
        name = requireText(name, "Name");
        username = requireText(username, "Username");

        if (!username.matches("[A-Za-z0-9_.-]{3,50}")) {
            throw new IllegalArgumentException(
                    "Username must be 3-50 characters (letters, digits, '.', '_' or '-').");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.");
        }
        if (userDao.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("The username '" + username + "' is already taken.");
        }

        User user = new User(0, name, username, PasswordHasher.hash(password), DEFAULT_ROLE);
        try {
            return userDao.save(user);
        } catch (SQLIntegrityConstraintViolationException e) {
            // Another registration with the same username happened in between
            throw new IllegalArgumentException("The username '" + username + "' is already taken.", e);
        }
    }

    /**
     * @return the user if the username exists and the password matches
     */
    public Optional<User> login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Please enter your username and password.");
        }
        return userDao.findByUsername(username.trim())
                .filter(user -> PasswordHasher.verify(password, user.getPasswordHash()));
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be empty.");
        }
        return value.trim();
    }
}

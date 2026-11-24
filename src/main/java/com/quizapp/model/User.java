
package com.quizapp.model;

public class User {

    // Attributes
    private int userId;
    private String name;
    private String username;
    private String passwordHash;
    private String role;

    // Constructor
    public User(int userId, String name, String username,
                String passwordHash, String role) {

        this.userId = userId;
        this.name = name;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    // Getters
    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }
}

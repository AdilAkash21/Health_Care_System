package com.hms.auth;

/**
 * Represents an application user account.
 * For simplicity: username + passwordHash.
 */
public class User {
    private String username;
    private String passwordHash;

    // Required no-arg constructor for JSON libraries
    public User() {}

    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}

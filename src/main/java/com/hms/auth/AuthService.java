package com.hms.auth;

import com.hms.repo.JsonStore;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handles authentication and user persistence in users.json.
 * Also bootstraps a default admin account if no users exist.
 */
public class AuthService {

    private final JsonStore store;
    private final Path usersFile;

    // Gson needs a Type token to deserialize List<User>
    private static final Type USER_LIST_TYPE = new TypeToken<List<User>>() {}.getType();

    public AuthService(JsonStore store, Path usersFile) {
        this.store = store;
        this.usersFile = usersFile;

        // Ensure at least one default user exists
        bootstrapDefaultUser();
    }

    /**
     * Creates a default admin account if users.json is empty or missing.
     * Default login:
     *   username: admin
     *   password: admin123
     */
    private void bootstrapDefaultUser() {
        List<User> users = loadUsers();
        if (users.isEmpty()) {
            users.add(new User("admin", PasswordUtil.hashPassword("admin123")));
            store.write(usersFile, users);
        }
    }

    /**
     * Attempts login. Returns true if username/password match.
     */
    public boolean login(String username, String password) {
        Optional<User> user = loadUsers().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst();

        return user.isPresent() && PasswordUtil.verifyPassword(password, user.get().getPasswordHash());
    }

    /**
     * Registers a new user. Returns false if username already exists.
     */
    public boolean register(String username, String password) {
        List<User> users = loadUsers();

        boolean exists = users.stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(username));

        if (exists) return false;

        users.add(new User(username, PasswordUtil.hashPassword(password)));
        store.write(usersFile, users);
        return true;
    }

    private List<User> loadUsers() {
        List<User> users = store.read(usersFile, USER_LIST_TYPE);
        return users != null ? users : new ArrayList<>();
    }
}

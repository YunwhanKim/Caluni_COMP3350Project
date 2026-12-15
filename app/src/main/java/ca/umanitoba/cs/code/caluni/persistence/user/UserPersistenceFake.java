package ca.umanitoba.cs.code.caluni.persistence.user;

import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.EmailTakenException;
import ca.umanitoba.cs.code.caluni.model.exceptions.UsernameTakenException;
import ca.umanitoba.cs.code.caluni.utils.HashingUtils;

public class UserPersistenceFake implements UserPersistence {
    public static final String TEST_USERNAME = "student";
    public static final String TEST_PASSWORD = "password123";

    private final Map<String, User> users = new HashMap<>();
    private long idCounter = 1000000;

    public UserPersistenceFake() {
        // default data
        insertUser(
                new User(1L, TEST_USERNAME, HashingUtils.hashString(TEST_PASSWORD),
                        "Test", "Student", "student@myumanitoba.ca")
        );
    }

    @Override
    @Nullable
    public User getUser(String username) {
        Objects.requireNonNull(username);
        return users.get(username);
    }

    @Override
    public void insertUser(User user) {
        Objects.requireNonNull(user);
        String username = user.getUsername();
        if (users.containsKey(username)) {
            throw new UsernameTakenException();
        }
        for (User existingUser : users.values()) {
            if (Objects.equals(existingUser.getEmail(), user.getEmail())) {
                throw new EmailTakenException();
            }
        }
        user.setId(idCounter++);
        users.put(username, user);
    }
}

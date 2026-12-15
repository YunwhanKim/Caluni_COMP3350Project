package ca.umanitoba.cs.code.caluni.persistence.user;

import androidx.annotation.Nullable;

import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.EmailTakenException;

/**
 * A UserPersistence manages registered users.
 */
public interface UserPersistence {

    /**
     * Get a User object from a username.
     *
     * @param username the username of the user.
     * @return the User object corresponding to that user, or null if the username does not exist.
     */
    @Nullable
    User getUser(String username);

    /**
     * Add a new User.
     *
     * @param user the new User to be added.
     * @throws EmailTakenException if the email address is already registered.
     */
    void insertUser(User user);
}

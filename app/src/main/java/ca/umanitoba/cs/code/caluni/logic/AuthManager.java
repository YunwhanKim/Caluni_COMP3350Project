package ca.umanitoba.cs.code.caluni.logic;

import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.AuthenticationException;
import ca.umanitoba.cs.code.caluni.model.exceptions.EmailTakenException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidUserException;
import ca.umanitoba.cs.code.caluni.model.exceptions.UsernameTakenException;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistence;

public class AuthManager {

    private final UserPersistence users;
    private User currentUser;

    public AuthManager(UserPersistence users) {
        this.users = users;
        this.currentUser = null;
    }

    /**
     *
     * @param username  username for new user trying to be created
     * @param password  password for new user trying to be created
     * @param firstName first name of new user
     * @param lastName  last name of new user
     * @param email     email address of new user
     * @return User object representing new user
     * @throws InvalidUserException   if any of the fields entered have invalid form/state
     * @throws UsernameTakenException if another user already has the username
     * @throws EmailTakenException    if another user already has the email address
     */
    public User register(String username, String password, String firstName, String lastName, String email) throws InvalidUserException, UsernameTakenException {
        // validates the fields before the lookup, so a null username can't be looked up
        User user = new User(username, password, firstName, lastName, email);
        if (users.getUser(user.getUsername()) != null) {
            throw new UsernameTakenException();
        }
        users.insertUser(user);

        currentUser = user;
        return user;

    }

    /**
     *
     * @param username username for user trying to log in
     * @param password password of user trying to log in
     * @return object representing the logged-in user
     * @throws AuthenticationException if the username is invalid/doesn't exist or the password is incorrect
     */
    public User login(String username, String password) throws AuthenticationException {
        User user = (username == null) ? null : this.users.getUser(username.trim());
        if (user == null || !user.checkPassword(password)) {
            throw new AuthenticationException();
        }
        currentUser = user;
        return user;

    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }


}

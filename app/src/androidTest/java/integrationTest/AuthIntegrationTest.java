package integrationTest;

import static org.junit.Assert.*;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import ca.umanitoba.cs.code.caluni.logic.AuthManager;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.AuthenticationException;
import ca.umanitoba.cs.code.caluni.model.exceptions.UsernameTakenException;
import ca.umanitoba.cs.code.caluni.persistence.user.*;

public class AuthIntegrationTest {
    private static final String USERNAME = "asd";
    private static final String PASSWORD = "asdasdasd";
    private InMemoryDatabaseHelper database;
    private UserPersistence up;
    private AuthManager authManager;

    @Before
    public void setUp() {
        database = new InMemoryDatabaseHelper();
        up = new UserPersistenceSQL(InMemoryDatabaseHelper.PATH, database);
        authManager = new AuthManager(up);
    }

    @After
    public void tearDown() {
        database.close();
    }

    /**
     * test registering behavior
     */
    @Test
    public void testRegister() {

        // register a new user
        User user = registerStudent();

        // currentUser should not be null because the user is logged in after registering
        assertNotNull(user.getId());
        assertSame(user, authManager.getCurrentUser());
        assertTrue(authManager.isLoggedIn());

        // try retrieving the user from the database
        User storedUser = up.getUser(user.getUsername());
        assertNotNull(storedUser);
        assertEquals(user.getId(), storedUser.getId()); // should be the same user

        // check that SQLite saved the password hash created during registration
        assertNotEquals(PASSWORD, storedUser.getPasswordHashString());
        assertEquals(user.getPasswordHashString(), storedUser.getPasswordHashString());
        assertTrue(storedUser.checkPassword(PASSWORD));

        // throw the exception if the same username is registered
        assertThrows(UsernameTakenException.class, () -> authManager.register(USERNAME, PASSWORD, "patrick", "ch", "patrickch@example.com"));
    }

    /**
     * test login behavior
     */
    @Test
    public void testLogin() {
        registerStudent();

        // register a second student
        User user2 = authManager.register("qwe", "asdasdasda", "patrick", "ch", "qwe@example.com");

        AuthManager loginManager = new AuthManager(up); // need new AuthManager because after registering the user is logged in automatically

        // test wrong password
        assertThrows(AuthenticationException.class, () -> loginManager.login(USERNAME, "wrong"));
        // wrong username
        assertThrows(AuthenticationException.class, () -> loginManager.login("asdasd", PASSWORD));

        assertNull(loginManager.getCurrentUser());
        assertFalse(loginManager.isLoggedIn());

        // successful login
        loginManager.login(USERNAME, PASSWORD);
        assertNotNull(loginManager.getCurrentUser());
        assertTrue(loginManager.isLoggedIn());

        // when user logged out, currentUser should be null
        loginManager.logout();
        assertFalse(loginManager.isLoggedIn());
        assertNull(loginManager.getCurrentUser());

        // when different user logs in, currentUser should be updated
        User loggedInUser2 = loginManager.login("qwe", "asdasdasda");
        assertEquals(user2.getId(), loggedInUser2.getId());
        assertSame(loggedInUser2, loginManager.getCurrentUser());
        assertTrue(loginManager.isLoggedIn());
    }

    private User registerStudent() {
        return authManager.register(USERNAME, PASSWORD, "patrick", "ch", "patrickch@example.com");
    }
}

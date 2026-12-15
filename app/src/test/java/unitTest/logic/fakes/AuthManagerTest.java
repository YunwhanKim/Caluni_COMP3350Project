package unitTest.logic.fakes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import ca.umanitoba.cs.code.caluni.logic.AuthManager;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.AuthenticationException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidEmailException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidPasswordException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidUserException;
import ca.umanitoba.cs.code.caluni.model.exceptions.UsernameTakenException;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistenceFake;

public class AuthManagerTest {

    private AuthManager authManager;

    @Before
    public void setUp() {
        authManager = new AuthManager(new UserPersistenceFake());
    }

    /**
     * test that registering creates a user, logs them in, and lets them log in again later
     */
    @Test
    public void testRegister() {
        User user = authManager.register("  newstudent ", "password456", " John ", "Smith", "john@example.com ");

        assertEquals("newstudent", user.getUsername());
        assertEquals("John Smith", user.getName());
        assertEquals("john@example.com", user.getEmail());
        assertTrue(authManager.isLoggedIn());
        assertEquals(user, authManager.getCurrentUser());

        authManager.logout();
        assertEquals(user, authManager.login("newstudent", "password456"));
    }

    /**
     * test that a username can only be registered once
     */
    @Test
    public void testRegisterUsernameTaken() {
        assertThrows(UsernameTakenException.class, () -> authManager.register(UserPersistenceFake.TEST_USERNAME,
                "password456", "John", "Smith", "john@example.com"));
        assertFalse(authManager.isLoggedIn());
    }

    /**
     * test that registering with empty/invalid fields throws the matching exception
     */
    @Test
    public void testRegisterInvalidFields() {
        assertThrows(InvalidUserException.class,
                () -> authManager.register("   ", "password456", "John", "Smith", "john@example.com"));
        assertThrows(InvalidUserException.class,
                () -> authManager.register(null, "password456", "John", "Smith", "john@example.com"));
        assertThrows(InvalidEmailException.class,
                () -> authManager.register("newstudent", "password456", "John", "Smith", "john@example"));
        assertThrows(InvalidPasswordException.class,
                () -> authManager.register("newstudent", "short", "John", "Smith", "john@example.com"));
        assertFalse(authManager.isLoggedIn());
    }

    /**
     * test logging in and out with correct/incorrect credentials
     */
    @Test
    public void testLogin() {
        assertThrows(AuthenticationException.class,
                () -> authManager.login(UserPersistenceFake.TEST_USERNAME, "wrongpassword"));
        assertThrows(AuthenticationException.class,
                () -> authManager.login("nobody", UserPersistenceFake.TEST_PASSWORD));
        assertFalse(authManager.isLoggedIn());

        authManager.login(UserPersistenceFake.TEST_USERNAME, UserPersistenceFake.TEST_PASSWORD);
        assertTrue(authManager.isLoggedIn());

        authManager.logout();
        assertFalse(authManager.isLoggedIn());
        assertNull(authManager.getCurrentUser());
    }
}

package unitTest.logic;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.junit.Before;
import org.junit.Test;

import ca.umanitoba.cs.code.caluni.logic.AuthManager;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.AuthenticationException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidEmailException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidPasswordException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidUserException;
import ca.umanitoba.cs.code.caluni.model.exceptions.UsernameTakenException;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistence;

public class UserLoginRegisterTest {
    private UserPersistence up;
    private AuthManager authManager;

    @Before
    public void setUp() {
        up = mock(UserPersistence.class);
        authManager = new AuthManager(up);
    }

    /**
     * test for register behavior
     */
    @Test
    public void testRegister() {
        // register a new user
        User user = authManager.register("asd", "asdasdasd", "patrick", "ch", "patrickch@example.com ");

        when(up.getUser("asd")).thenReturn(user); // set mockito to return the user we just created
        assertNotNull(authManager.getCurrentUser()); // currentUser should not be null
        assertTrue(authManager.isLoggedIn()); // new user should be logged in after registering
        // verify interaction
        verify(up).getUser("asd");
        verify(up).insertUser(same(user));

        // can't register the same username
        assertThrows(UsernameTakenException.class, () -> authManager.register("asd", "asdasdasd", "patrick", "ch", "patrickch@example.com "));

    }

    /**
     * test registering with invalid inputs
     */
    @Test
    public void testRegisterInvalidFields() {
        // empty username
        assertThrows(InvalidUserException.class, () -> authManager.register(" ", "asdasdasd", "patrick", "ch", "patrickch@example.com"));
        // null username
        assertThrows(InvalidUserException.class, () -> authManager.register(null, "asdasdasd", "patrick", "ch", "patrickch@example.com"));
        // invalid email
        assertThrows(InvalidEmailException.class, () -> authManager.register("student", "asdasdasd", "patrick", "ch", "patrickch"));
        // invalid password
        assertThrows(InvalidPasswordException.class, () -> authManager.register("student", "asdasd", "patrick", "ch", "patrickch@example.com"));

        assertFalse(authManager.isLoggedIn());
        assertNull(authManager.getCurrentUser());
        verifyNoInteractions(up);
    }

    /**
     * test login behavior
     */
    @Test
    public void testLogin() {
        User user = new User("asd", "asdasdasd", "patrick", "ch", "patrickch@example.com ");
        User user2 = new User("qwe", "asdasdasd", "patrick", "ch", "qwe@example.com ");
        when(up.getUser("asd")).thenReturn(user);
        when(up.getUser("qwe")).thenReturn(user2);

        // wrong password
        assertThrows(AuthenticationException.class, () -> authManager.login("asd", "asd"));
        // wrong username
        assertThrows(AuthenticationException.class, () -> authManager.login("asdasd", "asdasdasd"));
        // null username
        assertThrows(AuthenticationException.class, () -> authManager.login(null, "asdasdasd"));
        // null password
        assertThrows(AuthenticationException.class, () -> authManager.login("asd", null));

        // failed login should keep currentUser null
        assertNull(authManager.getCurrentUser());
        assertFalse(authManager.isLoggedIn());

        // successful login
        assertSame(user, authManager.login("asd", "asdasdasd"));
        assertSame(user, authManager.getCurrentUser());
        assertTrue(authManager.isLoggedIn());
        assertNotNull(authManager.getCurrentUser());

        // verify interaction
        verify(up, times(3)).getUser("asd");

        // when user logged out, currentUser should be null
        authManager.logout();
        assertFalse(authManager.isLoggedIn());
        assertNull(authManager.getCurrentUser());

        // when different user logs in, currentUser should be updated
        assertSame(user2, authManager.login("qwe", "asdasdasd"));
        assertSame(user2, authManager.getCurrentUser());
        assertTrue(authManager.isLoggedIn());
    }
}

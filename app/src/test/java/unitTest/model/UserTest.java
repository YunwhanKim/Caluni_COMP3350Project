package unitTest.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.password4j.Hash;

import org.junit.Test;

import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidEmailException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidPasswordException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidUserException;
import ca.umanitoba.cs.code.caluni.utils.HashingUtils;

public class UserTest {

    /**
     * test user creation
     */
    @Test
    public void testCreateUser() {
        User user = new User("student1", "password", "patrick", "ch", "patrick@example.com");

        assertNull(user.getId());
        assertEquals("student1", user.getUsername());
        assertEquals("patrick", user.getFirstName());
        assertEquals("ch", user.getLastName());
        assertEquals("patrick@example.com", user.getEmail());

        // persistence assigns the ID after saving the user
        user.setId(1L);
        assertEquals(Long.valueOf(1), user.getId());
    }

    /**
     * test that a new user's fields are trimmed, but the password is kept exactly as entered
     */
    @Test
    public void testCreateUserTrimsFields() {
        User user = new User("  student1 ", "password ", " patrick ", " ch ", " patrick@example.com ");

        assertEquals("student1", user.getUsername());
        assertEquals("patrick", user.getFirstName());
        assertEquals("ch", user.getLastName());
        assertEquals("patrick@example.com", user.getEmail());
        assertTrue(user.checkPassword("password "));
        assertFalse(user.checkPassword("password"));
    }

    /**
     * test that each empty/invalid field is rejected with the matching exception
     */
    @Test
    public void testCreateUserInvalidFields() {
        assertThrows(InvalidUserException.class,
                () -> new User("student1", "password", " ", "ch", "patrick@example.com"));
        assertThrows(InvalidUserException.class,
                () -> new User("student1", "password", "patrick", null, "patrick@example.com"));
        assertThrows(InvalidUserException.class,
                () -> new User("student1", "password", "patrick", "ch", ""));
        assertThrows(InvalidEmailException.class,
                () -> new User("student1", "password", "patrick", "ch", "patrick.example.com"));
        assertThrows(InvalidPasswordException.class,
                () -> new User("student1", "passwor", "patrick", "ch", "patrick@example.com"));
    }

    /**
     * test checking a password for a user loaded from storage
     */
    @Test
    public void testPasswordHashing() {
        Hash hash = HashingUtils.hashString("password");
        User user = new User(1L, "student2", hash, "patrick", "ch", "patrick@example.com");

        assertEquals(Long.valueOf(1), user.getId());
        assertEquals("student2", user.getUsername());
        assertEquals("patrick", user.getFirstName());
        assertEquals("ch", user.getLastName());
        assertEquals("patrick@example.com", user.getEmail());
        assertEquals(hash.getResult(), user.getPasswordHashString());
        assertTrue(user.checkPassword("password"));
        assertFalse(user.checkPassword("wrongpassword"));
        assertFalse(user.checkPassword(null));
    }
}

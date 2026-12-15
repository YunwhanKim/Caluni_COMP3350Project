package ca.umanitoba.cs.code.caluni.persistence.user;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import org.junit.Before;
import org.junit.Test;

import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.EmailTakenException;

public abstract class UserPersistenceTest {

    public abstract UserPersistence createUserPersistence();

    protected UserPersistence userPersistence;

    @Before
    public void setUp() {
        userPersistence = createUserPersistence();
    }

    @Test
    public void userInsertionAndRecall() {
        User user = new User(
                "testusername",
                "password456",
                "John",
                "Smith",
                "johnsmith@example.com"
        );
        userPersistence.insertUser(user);

        User retrievedUser = userPersistence.getUser("testusername");
        assertNotNull(retrievedUser);
        assertUserFieldsEquals(user, retrievedUser);
    }

    @Test
    public void gettingUserReturnsCorrectUser() {
        User user1 = new User("jpicard", "there_are_four_lights", "Jean-Luc", "Picard", "jlpicard@starfleet.space");
        User user2 = new User("kjaneway", "theres_coffee_in_that_nebula", "Kathryn", "Janeway", "kjaneway@starfleet.space");

        userPersistence.insertUser(user1);
        userPersistence.insertUser(user2);

        User retrievedUser = userPersistence.getUser("kjaneway");
        assertNotNull(retrievedUser);
        assertUserFieldsEquals(user2, retrievedUser);
    }

    @Test
    public void insertingUserAssignsID() {
        User user1 = new User("jpicard", "there_are_four_lights", "Jean-Luc", "Picard", "jlpicard@starfleet.space");
        userPersistence.insertUser(user1);

        assertNotNull(user1.getId());
    }

    @Test
    public void usersAreAssignedUniqueIDs() {
        User user1 = new User("jpicard", "there_are_four_lights", "Jean-Luc", "Picard", "jlpicard@starfleet.space");
        User user2 = new User("kjaneway", "theres_coffee_in_that_nebula", "Kathryn", "Janeway", "kjaneway@starfleet.space");

        userPersistence.insertUser(user1);
        userPersistence.insertUser(user2);

        assertNotEquals(user1.getId(), user2.getId());
    }

    @Test
    public void insertingDuplicateEmailRejectsSecondUser() {
        User first = new User("firstuser", "password456", "First", "User", "shared@example.com");
        User second = new User("seconduser", "password456", "Second", "User", "shared@example.com");
        userPersistence.insertUser(first);

        assertThrows(EmailTakenException.class, () -> userPersistence.insertUser(second));
        assertNull(second.getId());
        assertNull(userPersistence.getUser(second.getUsername()));

        User stored = userPersistence.getUser(first.getUsername());
        assertNotNull(stored);
        assertUserFieldsEquals(first, stored);
    }

    @Test
    public void gettingUserWithNothingStoredReturnsNull() {
        assertNull(userPersistence.getUser("anyusername"));
    }

    @Test
    public void gettingNonexistentUsernameReturnsNothing() {
        User user1 = new User("jpicard", "there_are_four_lights", "Jean-Luc", "Picard", "jlpicard@starfleet.space");
        User user2 = new User("kjaneway", "theres_coffee_in_that_nebula", "Kathryn", "Janeway", "kjaneway@starfleet.space");

        userPersistence.insertUser(user1);
        userPersistence.insertUser(user2);

        assertNull(userPersistence.getUser("commanderdata"));
    }

    @Test
    public void gettingBlankUsernameReturnsNothing() {
        User user1 = new User("jpicard", "there_are_four_lights", "Jean-Luc", "Picard", "jlpicard@starfleet.space");
        User user2 = new User("kjaneway", "theres_coffee_in_that_nebula", "Kathryn", "Janeway", "kjaneway@starfleet.space");

        userPersistence.insertUser(user1);
        userPersistence.insertUser(user2);

        assertNull(userPersistence.getUser(""));
        assertNull(userPersistence.getUser(" "));
        assertNull(userPersistence.getUser("\n"));
    }

    @Test
    public void insertingNullUserThrowsNullPointerException() {
        assertThrows(
                NullPointerException.class,
                () -> userPersistence.insertUser(null)
        );
    }

    @Test
    public void gettingNullUsernameThrowsNullPointerException() {
        assertThrows(
                NullPointerException.class,
                () -> userPersistence.getUser(null)
        );
    }

    /*
        Protected helper assertions
     */

    protected void assertUserFieldsEquals(User expected, User actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getUsername(), actual.getUsername());
        assertEquals(expected.getFirstName(), actual.getFirstName());
        assertEquals(expected.getLastName(), actual.getLastName());
        assertEquals(expected.getEmail(), actual.getEmail());
        assertEquals(expected.getPasswordHashString(), actual.getPasswordHashString());
    }

}

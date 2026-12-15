package integrationTest.persistence;

import static org.junit.Assert.assertNotNull;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistence;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistenceSQL;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistenceTest;

public class UserPersistenceSQLTest extends UserPersistenceTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();
    private String tempDBFilePath;

    @Override
    public UserPersistence createUserPersistence() {
        try {
            File tempDBFile = tempFolder.newFile();
            tempDBFilePath = tempDBFile.getAbsolutePath();
            return new UserPersistenceSQL(tempDBFilePath);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    public void savedUsersSurviveAcrossInitializations() {
        User user1 = new User("jpicard", "there_are_four_lights", "Jean-Luc", "Picard", "jlpicard@starfleet.space");
        User user2 = new User("kjaneway", "theres_coffee_in_that_nebula", "Kathryn", "Janeway", "kjaneway@starfleet.space");

        userPersistence.insertUser(user1);
        userPersistence.insertUser(user2);

        UserPersistence userPersistence2 = new UserPersistenceSQL(tempDBFilePath);

        User retrievedUser1 = userPersistence2.getUser("jpicard");
        User retrievedUser2 = userPersistence2.getUser("kjaneway");

        assertNotNull(retrievedUser1);
        assertNotNull(retrievedUser2);
        assertUserFieldsEquals(user1, retrievedUser1);
        assertUserFieldsEquals(user2, retrievedUser2);
    }
}

package integrationTest.persistence;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistence;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistenceSQL;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistenceTest;

public class RegistrationPersistenceSQLTest extends RegistrationPersistenceTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();
    String tempDBFilePath;

    @Override
    public RegistrationPersistence createRegistrationPersistence() {
        try {
            File tempDBFile = tempFolder.newFile();
            tempDBFilePath = tempDBFile.getAbsolutePath();
            return new RegistrationPersistenceSQL(tempDBFilePath);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    public void savedRegistrationsSurviveAcrossInitializations() {
        registrationPersistence.insertRegistration(1234, 11111);
        registrationPersistence.insertRegistration(1234, 22222);
        registrationPersistence.insertRegistration(5678, 33333);
        registrationPersistence.insertRegistration(5678, 44444);

        RegistrationPersistence registrationPersistence2 = new RegistrationPersistenceSQL(tempDBFilePath);

        List<Integer> retrievedUserCrns1 = registrationPersistence2.getRegisteredCrns(1234);
        List<Integer> retrievedUserCrns2 = registrationPersistence2.getRegisteredCrns(5678);

        assertEquals(2, retrievedUserCrns1.size());
        assertEquals(2, retrievedUserCrns2.size());

        assertTrue(retrievedUserCrns1.containsAll(List.of(11111, 22222)));
        assertTrue(retrievedUserCrns2.containsAll(List.of(33333, 44444)));
    }

}

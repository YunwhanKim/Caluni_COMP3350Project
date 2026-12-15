package ca.umanitoba.cs.code.caluni.persistence.registration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

/**
 * This is an abstract testing class that defines common tests for all RegistrationPersistence
 * implementations.
 */
public abstract class RegistrationPersistenceTest {

    /**
     * Creates a new RegistrationPersistence
     *
     * @return a new RegistrationPersistence
     */
    public abstract RegistrationPersistence createRegistrationPersistence();

    protected RegistrationPersistence registrationPersistence;

    @Before
    public void setUp() {
        registrationPersistence = createRegistrationPersistence();
    }

    /*
        ===================================================
        Tests for .insertRegistration() and .isRegistered()
        ===================================================
     */

    @Test
    public void insertRegistrationInsertsCorrectly() {
        registrationPersistence.insertRegistration(1234, 11111);
        assertTrue(registrationPersistence.isRegistered(1234, 11111));
        assertEquals(1, registrationPersistence.getRegisteredCrns(1234).size());
    }

    @Test
    public void nothingChangesWhenInsertingAlreadyExistingRegistration() {
        registrationPersistence.insertRegistration(1234, 11111);
        registrationPersistence.insertRegistration(1234, 11111);
        assertTrue(registrationPersistence.isRegistered(1234, 11111));
        assertEquals(1, registrationPersistence.getRegisteredCrns(1234).size());
    }

    @Test
    public void isRegisteredOnlyChecksRegistrationsFromSpecifiedUserID() {
        registrationPersistence.insertRegistration(1234, 11111);
        registrationPersistence.insertRegistration(5678, 22222);

        assertTrue(registrationPersistence.isRegistered(1234, 11111));
        assertTrue(registrationPersistence.isRegistered(5678, 22222));
        assertFalse(registrationPersistence.isRegistered(1234, 22222));
        assertFalse(registrationPersistence.isRegistered(5678, 11111));
    }

    @Test
    public void isRegisteredReturnsNothingWhenNoRegistrationsUnderUserID() {
        registrationPersistence.insertRegistration(1234, 11111);
        assertFalse(registrationPersistence.isRegistered(5678, 11111));
    }

    @Test
    public void isRegisteredReturnsNothingWhenNoRegistrationsExist() {
        assertFalse(registrationPersistence.isRegistered(1234, 11111));
    }

    /*
        =========================================================
        Tests for .getRegisteredCrns() and .deleteRegistration();
        =========================================================
     */

    @Test
    public void getRegisteredCrnsReturnsCorrectCrns() {
        registrationPersistence.insertRegistration(1234, 11111);
        registrationPersistence.insertRegistration(1234, 22222);
        registrationPersistence.insertRegistration(1234, 33333);
        registrationPersistence.insertRegistration(5678, 44444);
        registrationPersistence.insertRegistration(5678, 55555);
        registrationPersistence.insertRegistration(5678, 66666);

        List<Integer> expectedCrnsUser1 = List.of(11111, 22222, 33333);
        List<Integer> expectedCrnsUser2 = List.of(44444, 55555, 66666);
        List<Integer> retrievedCrnsUser1 = registrationPersistence.getRegisteredCrns(1234);
        List<Integer> retrievedCrnsUser2 = registrationPersistence.getRegisteredCrns(5678);

        assertEquals(expectedCrnsUser1.size(), retrievedCrnsUser1.size());
        assertEquals(expectedCrnsUser2.size(), retrievedCrnsUser2.size());
        assertTrue(retrievedCrnsUser1.containsAll(expectedCrnsUser1));
        assertTrue(retrievedCrnsUser2.containsAll(expectedCrnsUser2));
    }

    @Test
    public void changingReturnedCrnListDoesNotChangeRegistrations() {
        registrationPersistence.insertRegistration(1234, 11111);

        List<Integer> retrievedCrns = registrationPersistence.getRegisteredCrns(1234);
        retrievedCrns.set(0, 5678);

        assertTrue(registrationPersistence.isRegistered(1234, 11111));
        assertFalse(registrationPersistence.isRegistered(5678, 11111));
    }

    @Test
    public void deleteRegistrationDeletesOnlySpecifiedRegistration() {
        registrationPersistence.insertRegistration(1234, 11111);
        registrationPersistence.insertRegistration(1234, 22222);
        registrationPersistence.insertRegistration(1234, 33333);
        registrationPersistence.deleteRegistration(1234, 11111);

        assertTrue(registrationPersistence.isRegistered(1234, 22222));
        assertTrue(registrationPersistence.isRegistered(1234, 33333));
        assertFalse(registrationPersistence.isRegistered(1234, 11111));
    }

    @Test
    public void deleteRegistrationDoesNothingWhenUserIsNotRegisteredForSpecifiedCRN() {
        registrationPersistence.insertRegistration(1234, 11111);
        registrationPersistence.insertRegistration(1234, 22222);
        registrationPersistence.insertRegistration(1234, 33333);
        registrationPersistence.insertRegistration(5678, 44444);
        registrationPersistence.deleteRegistration(1234, 44444);

        assertEquals(3, registrationPersistence.getRegisteredCrns(1234).size());
        assertTrue(registrationPersistence.isRegistered(5678, 44444));
    }

    @Test
    public void deleteRegistrationDoesNothingWhenUserIdDoesNotExist() {
        registrationPersistence.insertRegistration(1234, 11111);
        registrationPersistence.insertRegistration(1234, 22222);
        registrationPersistence.insertRegistration(1234, 33333);
        registrationPersistence.deleteRegistration(5678, 11111);

        assertEquals(3, registrationPersistence.getRegisteredCrns(1234).size());
    }

    @Test
    public void deleteRegistrationDoesNothingWhenNoRegistrationsExist() {
        registrationPersistence.deleteRegistration(1234, 11111);
        assertTrue(registrationPersistence.getRegisteredCrns(1234).isEmpty());
    }

}

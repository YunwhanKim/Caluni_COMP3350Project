package ca.umanitoba.cs.code.caluni.persistence.registration;

import java.util.List;

/**
 * A RegistrationPersistence manages section registrations.
 */
public interface RegistrationPersistence {
    /**
     * Register a User for the Section(s) with this CRN. Inserting a registration that already
     * exists does nothing.
     *
     * @param userId the ID of the User to be registered.
     * @param crn    the CRN of the Section(s).
     */
    void insertRegistration(long userId, int crn);

    /**
     * Check if a user is registered in a Section.
     *
     * @param userId the ID of the User.
     * @param crn    the CRN of the Section(s).
     * @return whether the user is registered.
     */
    boolean isRegistered(long userId, int crn);

    /**
     * Get the CRNs of all Sections a User is registered in.
     *
     * @param userId the ID of the User.
     * @return a list of CRNs that the user is registered in.
     */
    List<Integer> getRegisteredCrns(long userId);

    /**
     * De-register a user from a CRN.
     *
     * @param userId the ID of the User.
     * @param crn    the CRN of the Section(s).
     */
    void deleteRegistration(long userId, int crn);
}
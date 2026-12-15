package unitTest.logic;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import ca.umanitoba.cs.code.caluni.logic.ScheduleManager;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.AlreadyRegisteredException;
import ca.umanitoba.cs.code.caluni.model.exceptions.ScheduleConflictException;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistence;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistence;

public class AddClassTest {
    private SectionPersistence sp;
    private RegistrationPersistence rp;
    private ScheduleManager scheduleManager;

    @Before
    public void setUp() {
        sp = mock(SectionPersistence.class);
        rp = mock(RegistrationPersistence.class);
        scheduleManager = new ScheduleManager(rp, sp);
    }

    /**
     * test adding a class and reject the second add
     */
    @Test
    public void testAddClass() {
        User user = savedUser();
        Section section = scheduledSection(12345, "09:00", "09:50");
        when(sp.getAllSections()).thenReturn(List.of(section));
        when(rp.getRegisteredCrns(1L)).thenReturn(List.of());

        // add a class to the user's empty schedule
        scheduleManager.addClass(user, 12345);
        verify(rp).insertRegistration(1L, 12345);

        // tell the mock the first registration was saved
        when(rp.isRegistered(1L, 12345)).thenReturn(true);

        // should throw an exception since the user is already registered
        assertThrows(AlreadyRegisteredException.class, () -> scheduleManager.addClass(user, 12345));

        // only the first attempt should have inserted a registration
        verify(rp).insertRegistration(1L, 12345);
    }

    /**
     * test adding a class with conflicting time
     */
    @Test
    public void testRejectClassWithConflictingTime() {
        User user = savedUser();
        Section registered = scheduledSection(12345, "09:00", "09:50"); // the user registered class
        Section overlap = scheduledSection(23456, "09:30", "10:20"); // a different class but with conflicting class time
        when(sp.getAllSections()).thenReturn(List.of(registered, overlap));
        when(rp.getRegisteredCrns(1L)).thenReturn(List.of(12345));

        // should throw an exception since the user is trying to register a class with conflicting time
        assertThrows(ScheduleConflictException.class, () -> scheduleManager.addClass(user, 23456));

        verify(rp, never()).insertRegistration(1L, 23456);
    }

    /**
     * test retrieving the sections on a user's schedule
     */
    @Test
    public void testGetScheduleReturnsRegisteredSections() {
        User user = savedUser();
        Section first = scheduledSection(12345, "09:00", "09:50");
        Section second = scheduledSection(12346, "11:30", "12:20");
        Section unregistered = scheduledSection(23456, "13:30", "14:20");
        when(sp.getAllSections()).thenReturn(List.of(first, second, unregistered));
        when(rp.getRegisteredCrns(1L)).thenReturn(List.of(12345, 12346));

        // return both classes for the registered CRN and skip the unregistered section
        assertEquals(List.of(first, second), scheduleManager.getSchedule(user));
    }

    // give the mock user an ID so the ScheduleManager treats it as a saved account
    private User savedUser() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        return user;
    }

    // make each test section meet on the same days and dates
    private Section scheduledSection(int crn, String startTime, String endTime) {
        return new Section(null, crn, "A01", null, "2026-09-09", "2026-12-11", "MWF",
                startTime, endTime, null, null, new Semester("F2026"));
    }
}

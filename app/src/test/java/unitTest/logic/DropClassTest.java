package unitTest.logic;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import org.junit.Test;

import ca.umanitoba.cs.code.caluni.logic.ScheduleManager;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistence;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistence;

public class DropClassTest {

    /**
     * test dropping a class
     */
    @Test
    public void testDropClass() {
        long userId = 1L;
        int crn = 12345;

        User user = mock(User.class);
        RegistrationPersistence registrations = mock(RegistrationPersistence.class);
        ScheduleManager scheduleManager = new ScheduleManager(registrations, mock(SectionPersistence.class));
        when(user.getId()).thenReturn(userId);
        when(registrations.isRegistered(userId, crn)).thenReturn(true);

        scheduleManager.dropClass(user, crn);

        // verify that the correct methods were called
        verify(registrations).isRegistered(userId, crn);
        verify(registrations).deleteRegistration(userId, crn);
        verifyNoMoreInteractions(registrations);
    }
}

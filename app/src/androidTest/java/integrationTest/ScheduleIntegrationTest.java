package integrationTest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import ca.umanitoba.cs.code.caluni.logic.ScheduleManager;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.AlreadyRegisteredException;
import ca.umanitoba.cs.code.caluni.model.exceptions.ScheduleConflictException;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSourceInitializationPackage;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistence;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistenceSQL;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistence;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistenceSQL;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistence;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistenceSQL;

public class ScheduleIntegrationTest {
    private InMemoryDatabaseHelper database;
    private UserPersistence up;
    private SectionPersistence sp;
    private RegistrationPersistence rp;
    private ScheduleManager scheduleManager;

    @Before
    public void setUp() {
        database = new InMemoryDatabaseHelper();

        up = new UserPersistenceSQL(InMemoryDatabaseHelper.PATH, database);
        sp = new SectionPersistenceSQL(InMemoryDatabaseHelper.PATH, database);
        rp = new RegistrationPersistenceSQL(InMemoryDatabaseHelper.PATH, database);
        scheduleManager = new ScheduleManager(rp, sp);
    }

    @After
    public void tearDown() {
        database.close();
    }

    /**
     * test adding a class and rejecting the second add
     */
    @Test
    public void testAddClass() {
        User user = addUser();
        Semester fall = new Semester("F2026");
        Course c1 = createCourse(1010);
        Section s1 = createSection(fall, c1, 12345, "09:00", "09:50");
        sp.initialize(() -> new DataSourceInitializationPackage(
                List.of(),
                List.of(c1),
                List.of(),
                List.of(s1),
                List.of(fall)
        ));

        // add a class to the user's empty schedule and check the saved CRN
        scheduleManager.addClass(user, 12345);
        assertEquals(List.of(12345), rp.getRegisteredCrns(user.getId()));

        // should throw an exception since the user is already registered
        assertThrows(AlreadyRegisteredException.class, () -> scheduleManager.addClass(user, 12345));
        assertEquals(List.of(12345), rp.getRegisteredCrns(user.getId()));
    }

    /**
     * test dropping two classes and rejecting a repeated drop
     */
    @Test
    public void testDropClass() {
        User user = addUser();
        Semester fall = new Semester("F2026");

        // create 3 courses with its section
        Course c1 = createCourse(1010);
        Course c2 = createCourse(1020);
        Course c3 = createCourse(2080);
        Section s1 = createSection(fall, c1, 12345, "09:00", "09:50");
        Section s2 = createSection(fall, c2, 23456, "11:30", "12:20");
        Section s3 = createSection(fall, c3, 34567, "13:30", "14:20");

        // initialize the course table
        sp.initialize(() -> new DataSourceInitializationPackage(
                List.of(), List.of(c1, c2, c3), List.of(),
                List.of(s1, s2, s3), List.of(fall)));

        // add three classes with those 3 classes
        scheduleManager.addClass(user, s1.getCRN());
        scheduleManager.addClass(user, s2.getCRN());
        scheduleManager.addClass(user, s3.getCRN());
        assertEquals(3, scheduleManager.getSchedule(user).size());

        // drop 2 classes
        scheduleManager.dropClass(user, s1.getCRN());
        scheduleManager.dropClass(user, s2.getCRN());

        // dropping the first class again should fail because it is no longer registered
        assertThrows(IllegalArgumentException.class,
                () -> scheduleManager.dropClass(user, s1.getCRN()));

        // only the third class should remain in SQLite and on the user's schedule
        assertEquals(List.of(s3.getCRN()), rp.getRegisteredCrns(user.getId()));
        List<Section> schedule = scheduleManager.getSchedule(user);
        assertEquals(1, schedule.size());
        assertEquals(s3.getCRN(), schedule.get(0).getCRN());
    }

    /**
     * test adding a class with conflicting time
     */
    @Test
    public void testRejectClassWithConflictingTime() {
        User user = addUser();
        Semester fall = new Semester("F2026");
        Course c1 = createCourse(1010);
        Course c2 = createCourse(1020);
        Section s1 = createSection(fall, c1, 12345, "09:00", "09:50");
        Section s2 = createSection(fall, c2, 23456, "09:30", "10:20");
        sp.initialize(() -> new DataSourceInitializationPackage(
                List.of(),
                List.of(c1, c2),
                List.of(),
                List.of(s1, s2),
                List.of(fall)
        ));

        scheduleManager.addClass(user, 12345);

        // should throw an exception since the user is trying to register a class with conflicting time
        assertThrows(ScheduleConflictException.class, () -> scheduleManager.addClass(user, 23456));

        // the rejected class should not be saved
        List<Integer> saved = rp.getRegisteredCrns(user.getId());

        assertTrue(saved.contains(12345));
        assertFalse(saved.contains(23456));
    }

    /**
     * test retrieving only the sections registered by the given user
     */
    @Test
    public void testGetScheduleReturnsRegisteredSections() {
        User user = addUser();
        // create another user
        User user2 = new User("qwe", "asdasdasds", "patrick", "ch", "qwe@example.com");
        up.insertUser(user2); // insert it to table

        Semester fall = new Semester("F2026");
        Course c1 = createCourse(1010);
        Course c2 = createCourse(1020);
        Course c3 = createCourse(2080);
        Section s1 = createSection(fall, c1, 12345, "09:00", "09:50");
        Section s2 = createSection(fall, c2, 12346, "11:30", "12:20");
        Section s3 = createSection(fall, c3, 23456, "13:30", "14:20");
        sp.initialize(() -> new DataSourceInitializationPackage(
                List.of(),
                List.of(c1, c2, c3),
                List.of(),
                List.of(s1, s2, s3),
                List.of(fall)
        ));

        scheduleManager.addClass(user, 12345);
        scheduleManager.addClass(user, 12346);
        scheduleManager.addClass(user2, 23456);

        // get the saved section for user 1
        List<Section> scheduleUser1 = scheduleManager.getSchedule(user);
        assertEquals(2, scheduleUser1.size());

        // because the getSchedule returns a list of section
        // we need to make a separate list containing the saved section crn for testing
        List<Integer> user1CRN = new ArrayList<>();
        for (Section section : scheduleUser1) {
            user1CRN.add(section.getCRN());
        }

        // test if the saved section crn contains the expected crn
        assertTrue(user1CRN.contains(12345));
        assertTrue(user1CRN.contains(12346));

        // get the saved section for user 2
        List<Section> scheduleUser2 = scheduleManager.getSchedule(user2);
        assertEquals(1, scheduleUser2.size());

        List<Integer> user2CRN = new ArrayList<>();
        for (Section section : scheduleUser2) {
            user2CRN.add(section.getCRN());
        }

        assertTrue(user2CRN.contains(23456));

    }

    private User addUser() {
        User user = new User("asd", "asdasdasd", "patrick", "ch", "patrickch@example.com");
        up.insertUser(user);
        return user;
    }

    private Course createCourse(int courseNumber) {
        return new Course(courseNumber, "COMP", "COMP " + courseNumber, "", 3.0);
    }

    private Section createSection(Semester semester, Course course, int crn, String start, String end) {
        return new Section(null, crn, "A01", course, "2026-09-03", "2026-12-12", "MWF",
                start, end, null, null, semester);
    }
}

package ca.umanitoba.cs.code.caluni.persistence.section;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import ca.umanitoba.cs.code.caluni.model.Campus;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Instructor;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSource;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSourceEmpty;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSourceInitializationPackage;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSourceLocal;

/**
 * This is an abstract testing class that defines common tests for all SectionPersistence
 * implementations.
 */
public abstract class SectionPersistenceTest {

    /**
     * Creates a new SectionPersistence but does not initialize it
     *
     * @return an uninitialized SectionPersistence
     */
    public abstract SectionPersistence createSectionPersistence();

    protected SectionPersistence sectionPersistence;

    @Before
    public void setUp() {
        sectionPersistence = createSectionPersistence();
    }

    /*
        =======================
        Tests for .initialize()
        =======================
     */

    @Test
    public void initializeWithNullDataSourceThrowsNullPointerException() {
        NullPointerException e = assertThrows(
                NullPointerException.class,
                () -> sectionPersistence.initialize(null)
        );
        assertEquals("Data source cannot be null", e.getMessage());
    }

    @Test
    public void initializeGetsDataFromDataSource() {
        // Using a spy here means that DataSourceEmpty returns an empty initialization package
        // like the real one does, which is fine for this test since we are just checking that
        // .getPersistenceItems() is run
        DataSource spyDataSource = spy(DataSourceEmpty.class);

        sectionPersistence.initialize(spyDataSource);
        verify(spyDataSource).getPersistenceItems();
    }

    @Test
    public void callingInitializeTwiceDoesNotWriteTwice() {
        DataSource spyDataSource = spy(DataSourceEmpty.class);
        DataSource spyDataSource2 = spy(DataSourceEmpty.class);

        sectionPersistence.initialize(spyDataSource);
        sectionPersistence.initialize(spyDataSource2);

        verify(spyDataSource).getPersistenceItems();
        verify(spyDataSource2, never()).getPersistenceItems();
    }

    @Test
    public void dataSourceInitializationPackageIsStoredCorrectly() {
        List<Section> sectionList = getSampleSections(5);
        List<Campus> campusList = sectionList.stream().map(Section::getCampus).collect(Collectors.toList());
        List<Course> courseList = sectionList.stream().map(Section::getCourse).collect(Collectors.toList());
        List<Instructor> instructorList = sectionList.stream().map(Section::getInstructor).collect(Collectors.toList());
        List<Semester> semesterList = sectionList.stream().map(Section::getSemester).collect(Collectors.toList());

        DataSource mockDataSource = mock(DataSource.class);
        when(mockDataSource.getPersistenceItems()).thenReturn(
                new DataSourceInitializationPackage(
                        campusList,
                        courseList,
                        instructorList,
                        sectionList,
                        semesterList
                )
        );
        sectionPersistence.initialize(mockDataSource);

        List<Campus> retrievedCampuses = sectionPersistence.getAllCampuses();
        List<Course> retrievedCourses = sectionPersistence.getAllCourses();
        List<Instructor> retrievedInstructors = sectionPersistence.getAllInstructors();
        List<Section> retrievedSections = sectionPersistence.getAllSections();
        List<Semester> retrievedSemesters = sectionPersistence.getAllSemesters();

        assertEquals(5, retrievedCampuses.size());
        assertEquals(5, retrievedCourses.size());
        assertEquals(5, retrievedInstructors.size());
        assertEquals(5, retrievedSections.size());
        assertEquals(5, retrievedSemesters.size());

        for (int i = 0; i < 5; i++) {
            assertCampusFieldsEquals(campusList.get(i), retrievedCampuses.get(i));
            assertCourseFieldsEquals(courseList.get(i), retrievedCourses.get(i));
            assertInstructorFieldsEquals(instructorList.get(i), retrievedInstructors.get(i));
            assertSectionFieldsEquals(sectionList.get(i), retrievedSections.get(i));
            assertSemesterFieldsEquals(semesterList.get(i), retrievedSemesters.get(i));
        }
    }

    @Test
    public void itemsHaveUniqueIDs() {
        // Use DataSourceLocal since it's a large readily available dataset
        sectionPersistence.initialize(new DataSourceLocal());

        List<Campus> campuses = sectionPersistence.getAllCampuses();
        List<Course> courses = sectionPersistence.getAllCourses();
        List<Instructor> instructors = sectionPersistence.getAllInstructors();
        List<Section> sections = sectionPersistence.getAllSections();
        List<Semester> semesters = sectionPersistence.getAllSemesters();

        // If a hash set of a list is the same length as the list, then every item in the list is unique
        Set<Long> campusIDSet = new HashSet<>(new ArrayList<Long>(campuses.stream().map(Campus::getId).collect(Collectors.toList())));
        Set<Long> courseIDSet = new HashSet<>(new ArrayList<Long>(courses.stream().map(Course::getId).collect(Collectors.toList())));
        Set<Long> instructorIDSet = new HashSet<>(new ArrayList<Long>(instructors.stream().map(Instructor::getId).collect(Collectors.toList())));
        Set<Long> sectionIDSet = new HashSet<>(new ArrayList<Long>(sections.stream().map(Section::getId).collect(Collectors.toList())));
        Set<Long> semesterIDSet = new HashSet<>(new ArrayList<Long>(sectionPersistence.getAllSemesters().stream().map(Semester::getId).collect(Collectors.toList())));

        assertEquals(campuses.size(), campusIDSet.size());
        assertEquals(courses.size(), courseIDSet.size());
        assertEquals(instructors.size(), instructorIDSet.size());
        assertEquals(sections.size(), sectionIDSet.size());
        assertEquals(semesters.size(), semesterIDSet.size());
    }

    /*
        ==================================
        Tests for .get*BySemester() methods
        ==================================
     */

    @Test
    public void getCoursesBySemesterReturnsCorrectCoursesWithEqualSemesterObject() {
        List<Section> sectionList = getSampleSections(5);
        List<Semester> semesterList = sectionList.stream().map(Section::getSemester).collect(Collectors.toList());
        DataSource mockDataSource = mock(DataSource.class);
        when(mockDataSource.getPersistenceItems()).thenReturn(
                new DataSourceInitializationPackage(
                        sectionList.stream().map(Section::getCampus).collect(Collectors.toList()),
                        sectionList.stream().map(Section::getCourse).collect(Collectors.toList()),
                        sectionList.stream().map(Section::getInstructor).collect(Collectors.toList()),
                        sectionList,
                        semesterList
                )
        );

        sectionPersistence.initialize(mockDataSource);
        List<Course> retrievedCourses = sectionPersistence.getCoursesBySemester(semesterList.get(2));

        assertEquals(1, retrievedCourses.size());
        assertNotNull(retrievedCourses.get(0));

        for (Section s : sectionList) {
            if ((s.getCourse().getId().longValue() == retrievedCourses.get(0).getId().longValue())) {
                assertSemesterFieldsEquals(semesterList.get(2), s.getSemester());
            }
        }
    }

    @Test
    public void getCoursesBySemesterReturnsCorrectCoursesWithUnequalSemesterObject() {
        List<Section> sectionList = getSampleSections(5);
        List<Semester> semesterList = sectionList.stream().map(Section::getSemester).collect(Collectors.toList());
        DataSource mockDataSource = mock(DataSource.class);
        when(mockDataSource.getPersistenceItems()).thenReturn(
                new DataSourceInitializationPackage(
                        sectionList.stream().map(Section::getCampus).collect(Collectors.toList()),
                        sectionList.stream().map(Section::getCourse).collect(Collectors.toList()),
                        sectionList.stream().map(Section::getInstructor).collect(Collectors.toList()),
                        sectionList,
                        semesterList
                )
        );

        sectionPersistence.initialize(mockDataSource);
        Semester newSemester = new Semester(semesterList.get(2).getYear(), semesterList.get(2).getSeason());
        newSemester.setId(semesterList.get(2).getId());
        List<Course> retrievedCourses = sectionPersistence.getCoursesBySemester(newSemester);

        assertNotSame(newSemester, semesterList.get(2));
        assertEquals(1, retrievedCourses.size());
        assertNotNull(retrievedCourses.get(0));

        for (Section s : sectionList) {
            if ((s.getCourse().getId().longValue() == retrievedCourses.get(0).getId().longValue())) {
                assertSemesterFieldsEquals(newSemester, s.getSemester());
            }
        }
    }

    @Test
    public void getSectionsBySemesterReturnsCorrectSectionsWithEqualSemesterObject() {
        List<Section> sectionList = getSampleSections(5);
        List<Semester> semesterList = sectionList.stream().map(Section::getSemester).collect(Collectors.toList());
        DataSource mockDataSource = mock(DataSource.class);
        when(mockDataSource.getPersistenceItems()).thenReturn(
                new DataSourceInitializationPackage(
                        sectionList.stream().map(Section::getCampus).collect(Collectors.toList()),
                        sectionList.stream().map(Section::getCourse).collect(Collectors.toList()),
                        sectionList.stream().map(Section::getInstructor).collect(Collectors.toList()),
                        sectionList,
                        semesterList
                )
        );

        sectionPersistence.initialize(mockDataSource);
        List<Section> retrievedSections = sectionPersistence.getSectionsBySemester(semesterList.get(2));

        assertEquals(1, retrievedSections.size());
        assertNotNull(retrievedSections.get(0));
        assertSemesterFieldsEquals(semesterList.get(2), retrievedSections.get(0).getSemester());
    }

    @Test
    public void getSectionsBySemesterReturnsCorrectSectionsWithUnequalSemesterObject() {
        List<Section> sectionList = getSampleSections(5);
        List<Semester> semesterList = sectionList.stream().map(Section::getSemester).collect(Collectors.toList());
        DataSource mockDataSource = mock(DataSource.class);
        when(mockDataSource.getPersistenceItems()).thenReturn(
                new DataSourceInitializationPackage(
                        sectionList.stream().map(Section::getCampus).collect(Collectors.toList()),
                        sectionList.stream().map(Section::getCourse).collect(Collectors.toList()),
                        sectionList.stream().map(Section::getInstructor).collect(Collectors.toList()),
                        sectionList,
                        semesterList
                )
        );

        sectionPersistence.initialize(mockDataSource);
        Semester newSemester = new Semester(semesterList.get(2).getYear(), semesterList.get(2).getSeason());
        newSemester.setId(semesterList.get(2).getId());
        List<Section> retrievedSections = sectionPersistence.getSectionsBySemester(newSemester);

        assertNotSame(newSemester, semesterList.get(2));
        assertEquals(1, retrievedSections.size());
        assertNotNull(retrievedSections.get(0));
        assertSemesterFieldsEquals(newSemester, retrievedSections.get(0).getSemester());
    }

    /*
        ================================
        Tests for .getSectionsOfCourse()
        ================================
     */

    @Test
    public void getSectionsOfCourseReturnsCorrectSectionsWithEqualCourseObject() {
        List<Section> sectionList = getSampleSections(5);
        List<Course> courseList = sectionList.stream().map(Section::getCourse).collect(Collectors.toList());
        DataSource mockDataSource = mock(DataSource.class);
        when(mockDataSource.getPersistenceItems()).thenReturn(
                new DataSourceInitializationPackage(
                        sectionList.stream().map(Section::getCampus).collect(Collectors.toList()),
                        courseList,
                        sectionList.stream().map(Section::getInstructor).collect(Collectors.toList()),
                        sectionList,
                        sectionList.stream().map(Section::getSemester).collect(Collectors.toList())
                )
        );

        sectionPersistence.initialize(mockDataSource);
        List<Section> retrievedSections = sectionPersistence.getSectionsOfCourse(courseList.get(2));

        assertEquals(1, retrievedSections.size());
        assertNotNull(retrievedSections.get(0));
        assertCourseFieldsEquals(courseList.get(2), retrievedSections.get(0).getCourse());
    }

    @Test
    public void getSectionsOfCourseReturnsCorrectSectionsWithUnequalCourseObject() {
        List<Section> sectionList = getSampleSections(5);
        List<Course> courseList = sectionList.stream().map(Section::getCourse).collect(Collectors.toList());
        DataSource mockDataSource = mock(DataSource.class);
        when(mockDataSource.getPersistenceItems()).thenReturn(
                new DataSourceInitializationPackage(
                        sectionList.stream().map(Section::getCampus).collect(Collectors.toList()),
                        courseList,
                        sectionList.stream().map(Section::getInstructor).collect(Collectors.toList()),
                        sectionList,
                        sectionList.stream().map(Section::getSemester).collect(Collectors.toList())
                )
        );

        sectionPersistence.initialize(mockDataSource);
        Course oldCourse = courseList.get(2);
        Course newCourse = new Course(oldCourse.getCourseNumber(), oldCourse.getCourseCode(),
                oldCourse.getName(), oldCourse.getDescription(), oldCourse.getCreditHours());
        newCourse.setId(oldCourse.getId());
        List<Section> retrievedSections = sectionPersistence.getSectionsOfCourse(newCourse);

        assertNotSame(oldCourse, newCourse);
        assertEquals(1, retrievedSections.size());
        assertNotNull(retrievedSections.get(0));
        assertCourseFieldsEquals(newCourse, retrievedSections.get(0).getCourse());
    }

    /*
        ============================
        Protected helper assertions
        ============================
     */
    protected void assertCampusFieldsEquals(Campus expected, Campus actual) {
        // Campus is an optional parameter in Section so both being null is OK
        // We test for unintended nulls elsewhere
        if (expected == null) {
            assertNull(actual);
            return;
        }
        assertNotNull(actual);
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getCode(), actual.getCode());
        assertEquals(expected.getName(), actual.getName());
    }

    protected void assertCourseFieldsEquals(Course expected, Course actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getCourseCode(), actual.getCourseCode());
        assertEquals(expected.getCourseNumber(), actual.getCourseNumber());
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getDescription(), actual.getDescription());
        assertEquals(expected.getCreditHours(), actual.getCreditHours(), 0.005);
    }

    protected void assertInstructorFieldsEquals(Instructor expected, Instructor actual) {
        // See campus helper comment
        if (expected == null) {
            assertNull(actual);
            return;
        }
        assertNotNull(actual);
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getFirstName(), actual.getFirstName());
        assertEquals(expected.getLastName(), actual.getLastName());
    }

    protected void assertSectionFieldsEquals(Section expected, Section actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getCRN(), actual.getCRN());
        assertEquals(expected.getCode(), actual.getCode());
        assertCourseFieldsEquals(expected.getCourse(), actual.getCourse());
        assertEquals(expected.getStartDate(), actual.getStartDate());
        assertEquals(expected.getEndDate(), actual.getEndDate());
        assertEquals(expected.getDaysOfWeek(), actual.getDaysOfWeek());
        assertEquals(expected.getStartTime(), actual.getStartTime());
        assertEquals(expected.getEndTime(), actual.getEndTime());
        assertInstructorFieldsEquals(expected.getInstructor(), actual.getInstructor());
        assertCampusFieldsEquals(expected.getCampus(), actual.getCampus());
        assertSemesterFieldsEquals(expected.getSemester(), actual.getSemester());
    }

    protected void assertSemesterFieldsEquals(Semester expected, Semester actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getYear(), actual.getYear());
        assertEquals(expected.getSeason(), actual.getSeason());
    }

    /*
        ============================================
        Protected helper methods to get sample data
        ============================================
     */

    protected List<Campus> getSampleCampuses(int n) {
        final List<Campus> campuses = List.of(
                new Campus("OMP", "Olympus Mons Campus"),
                new Campus("UTP", "Utopia Planitia Campus"),
                new Campus("ACD", "Acidalia Planitia Campus"),
                new Campus("VAM", "Valles Marenaris Campus"),
                new Campus("HEP", "Hellas Planitia Campus")
        );
        List<Campus> result = new ArrayList<>();
        for (int i = 0; i < n; i++) result.add(campuses.get(i));
        return result;
    }

    protected List<Course> getSampleCourses(int n) {
        final List<Course> courses = List.of(
                new Course("TEST 1234", "Course name 1", "Course description 1", 3.0),
                new Course("TEST 5678", "Course name 2", "Course description 2", 4.0),
                new Course("TEST 9012", "Course name 3", "Course description 3", 1.5),
                new Course("TEST 3456", "Course name 4", "Course description 4", 5.0),
                new Course("TEST 7890", "Course name 5", "Course description 5", 6.0)
        );
        List<Course> result = new ArrayList<>();
        for (int i = 0; i < n; i++) result.add(courses.get(i));
        return result;
    }

    protected List<Instructor> getSampleInstructors(int n) {
        final List<Instructor> instructors = List.of(
                new Instructor("Jean-Luc", "Picard"),
                new Instructor("Kathryn", "Janeway"),
                new Instructor("James", "Kirk"),
                new Instructor("Benjamin", "Sisko"),
                new Instructor("William", "Riker")
        );
        List<Instructor> result = new ArrayList<>();
        for (int i = 0; i < n; i++) result.add(instructors.get(i));
        return result;
    }

    protected List<Section> getSampleSections(int n) {
        List<Campus> campusList = getSampleCampuses(5);
        List<Course> courseList = getSampleCourses(5);
        List<Instructor> instructorList = getSampleInstructors(5);
        List<Semester> semesterList = getSampleSemesters(5);
        List<Section> sectionList = List.of(
                new Section(null, 11111, "A01", courseList.get(0), "2026-09-01",
                        "2026-12-31", "MWF", "8:30", "9:20",
                        instructorList.get(0), campusList.get(0), semesterList.get(0)),
                new Section(null, 22222, "A02", courseList.get(1), "2027-01-01",
                        "2027-04-31", "TR", "9:30", "10:20",
                        instructorList.get(1), campusList.get(1), semesterList.get(1)),
                new Section(null, 33333, "B01", courseList.get(2), "2027-09-01",
                        "2027-12-31", "MWRF", "10:30", "11:20",
                        instructorList.get(2), campusList.get(2), semesterList.get(2)),
                new Section(null, 4444, "B02", courseList.get(3), "2028-01-01",
                        "2028-04-31", "TRF", "11:30", "12:20",
                        instructorList.get(3), campusList.get(3), semesterList.get(3)),
                new Section(null, 55555, "K01", courseList.get(4), "2028-09-01",
                        "2028-12-31", "MWR", "12:30", "13:20",
                        instructorList.get(4), campusList.get(4), semesterList.get(4))
        );
        List<Section> result = new ArrayList<>();
        for (int i = 0; i < n; i++) result.add(sectionList.get(i));
        return result;
    }

    protected List<Semester> getSampleSemesters(int n) {
        final List<Semester> semesters = List.of(
                new Semester("F2026"),
                new Semester("W2027"),
                new Semester("F2027"),
                new Semester("W2028"),
                new Semester("F2028")
        );
        List<Semester> result = new ArrayList<>();
        for (int i = 0; i < n; i++) result.add(semesters.get(i));
        return result;
    }

}

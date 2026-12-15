package unitTest.persistence.datasource;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import ca.umanitoba.cs.code.caluni.model.Campus;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Instructor;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.persistence.datasource.*;
import ca.umanitoba.cs.code.caluni.model.Semester;

public class DataSourceLocalTest {

    DataSource dataSource;

    @Before
    public void setUp() throws Exception {
        dataSource = new DataSourceLocal();
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void NoRequiredCampusFieldsAreNullOrInvalidAfterInitialization() {
        DataSourceInitializationPackage data = dataSource.getPersistenceItems();
        for (Campus campus : data.campusList()) {
            assertNull(campus.getId()); // DataSource should not assign an ID to anything
            assertNotNull(campus.getCode());
            assertNotNull(campus.getName());
        }
    }

    @Test
    public void NoRequiredCourseFieldsAreNullOrInvalidAfterInitialization() {
        DataSourceInitializationPackage data = dataSource.getPersistenceItems();
        for (Course course : data.courseList()) {
            assertNull(course.getId()); // DataSource should not assign an ID to anything
            assertNotNull(course.getCourseCode());
            assertNotNull(course.getName());
        }
    }

    @Test
    public void NoRequiredInstructorFieldsAreNullOrInvalidAfterInitialization() {
        DataSourceInitializationPackage data = dataSource.getPersistenceItems();
        for (Instructor instructor : data.instructorList()) {
            assertNull(instructor.getId()); // DataSource should not assign an ID to anything
            assertNotNull(instructor.getFirstName());
        }
    }

    @Test
    public void NoRequiredSectionFieldsAreNullOrInvalidAfterInitialization() {
        DataSourceInitializationPackage data = dataSource.getPersistenceItems();
        for (Section section : data.sectionList()) {
            assertNull(section.getId()); // DataSource should not assign an ID to anything
            assertNotNull(section.getCode());
            assertNotNull(section.getCourse());
            assertNotNull(section.getSemester());
        }
    }

    @Test
    public void NoRequiredSemesterFieldsAreNullOrInvalidAfterInitialization() {
        DataSourceInitializationPackage data = dataSource.getPersistenceItems();
        for (Semester semester : data.semesterList()) {
            assertNull(semester.getId()); // DataSource should not assign an ID to anything
        }
    }

}

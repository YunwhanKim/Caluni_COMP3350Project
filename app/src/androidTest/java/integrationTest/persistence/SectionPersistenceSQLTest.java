package integrationTest.persistence;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.database.SQLException;

import androidx.sqlite.SQLiteConnection;
import androidx.sqlite.SQLiteDriver;
import androidx.sqlite.SQLiteStatement;
import androidx.sqlite.driver.bundled.BundledSQLiteDriver;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ca.umanitoba.cs.code.caluni.model.Campus;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Instructor;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSource;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSourceInitializationPackage;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistence;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistenceSQL;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistenceTest;

public class SectionPersistenceSQLTest extends SectionPersistenceTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();
    private String tempDBFilePath;

    @Override
    public SectionPersistence createSectionPersistence() {
        /*
            Create a temporary testing directory to create a temporary .db file
            We cannot use :memory: here because SectionPersistence does not maintain
            its connection during it's lifetime
         */
        try {
            File tempDBFile = tempFolder.newFile();
            tempDBFilePath = tempDBFile.getAbsolutePath();
            return new SectionPersistenceSQL(tempDBFilePath);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Private helper to create a SectionPersistenceSQL with a custom (i.e. mock) SQLiteDriver
     */
    private SectionPersistence createSectionPersistence(SQLiteDriver driver) {
        try {
            File tempDBFile = tempFolder.newFile();
            tempDBFilePath = tempDBFile.getAbsolutePath();
            return new SectionPersistenceSQL(tempDBFilePath, driver);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    public void savedItemsSurviveAcrossInitializations() {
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

        SectionPersistence sectionPersistence2 = new SectionPersistenceSQL(tempDBFilePath);

        List<Campus> retrievedCampusList = sectionPersistence2.getAllCampuses();
        List<Course> retrievedCourseList = sectionPersistence2.getAllCourses();
        List<Instructor> retrievedInstructorList = sectionPersistence2.getAllInstructors();
        List<Section> retrievedSectionList = sectionPersistence2.getAllSections();
        List<Semester> retrievedSemesterList = sectionPersistence2.getAllSemesters();

        assertEquals(campusList.size(), retrievedCampusList.size());
        assertEquals(courseList.size(), retrievedCourseList.size());
        assertEquals(instructorList.size(), retrievedInstructorList.size());
        assertEquals(sectionList.size(), retrievedSectionList.size());
        assertEquals(semesterList.size(), retrievedSemesterList.size());

        for (int i = 0; i < campusList.size(); i++)
            assertCampusFieldsEquals(campusList.get(i), retrievedCampusList.get(i));
        for (int i = 0; i < courseList.size(); i++)
            assertCourseFieldsEquals(courseList.get(i), retrievedCourseList.get(i));
        for (int i = 0; i < instructorList.size(); i++)
            assertInstructorFieldsEquals(instructorList.get(i), retrievedInstructorList.get(i));
        for (int i = 0; i < sectionList.size(); i++)
            assertSectionFieldsEquals(sectionList.get(i), retrievedSectionList.get(i));
        for (int i = 0; i < semesterList.size(); i++)
            assertSemesterFieldsEquals(semesterList.get(i), retrievedSemesterList.get(i));
    }

    @Test
    public void passingBadDataSourceRollsBackInitialization() {
        SQLiteDriver driver = new BundledSQLiteDriver();
        sectionPersistence = createSectionPersistence(driver);
        DataSource mockDataSource = mock(DataSource.class);
        when(mockDataSource.getPersistenceItems()).thenReturn(
                new DataSourceInitializationPackage(
                        List.of(
                                new Campus("ABC", "Campus 1"),
                                new Campus("ABC", "Campus 2")
                        ),
                        new ArrayList<Course>(),
                        new ArrayList<Instructor>(),
                        new ArrayList<Section>(),
                        new ArrayList<Semester>()
                )
        );

        SQLException e = assertThrows(
                SQLException.class,
                () -> sectionPersistence.initialize(mockDataSource)
        );
        assertEquals("Error code: 2067, message: UNIQUE constraint failed: Campus.code", e.getMessage());
        assertDBTablesDoNotExist(driver.open(tempDBFilePath));
    }

    /**
     * Helper function that asserts that no tables exist in the database in the provided connection.
     *
     * @param conn the connection to the database to be checked
     */
    private void assertDBTablesDoNotExist(SQLiteConnection conn) {
        final String query = "SELECT COUNT(*) FROM sqlite_schema";
        try (SQLiteStatement statement = conn.prepare(query)) {
            statement.step();
            assertEquals(0, statement.getInt(0));
        }
    }
}

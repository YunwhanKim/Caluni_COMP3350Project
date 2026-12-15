package ca.umanitoba.cs.code.caluni.persistence.section;

import java.util.List;

import ca.umanitoba.cs.code.caluni.model.Campus;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Instructor;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSource;

/**
 * A SectionPersistence manages searches for Sections based on some broad parameters.
 */
public interface SectionPersistence {

    /**
     * Initializes an empty SectionPersistence using a DataSource which contains Section, Course,
     * Semester, Instructor, and Campus data. Does nothing if the SectionPersistence is already
     * initialized (which may have happened previously, in another session).
     *
     * @param dataSource the DataSource from which data will be taken.
     */
    void initialize(DataSource dataSource);

    /**
     * @return a list of all Campuses
     */
    List<Campus> getAllCampuses();

    /**
     * @return a list of all Courses
     */
    List<Course> getAllCourses();

    /**
     * @return a list of all Instructors
     */
    List<Instructor> getAllInstructors();

    /**
     * @return a list of all Sections
     */
    List<Section> getAllSections();

    /**
     * @return a list of all Semesters
     */
    List<Semester> getAllSemesters();

    /**
     * Get all courses with Sections taught in the specified Semester.
     *
     * @param semester the Semester
     * @return all Courses taught in the specified Semester
     */
    List<Course> getCoursesBySemester(Semester semester);

    /**
     * Get all Sections taught in the specified Semester.
     *
     * @param semester the specified Semester
     * @return a list of all Sections taught in the specified Semester
     */
    List<Section> getSectionsBySemester(Semester semester);

    /**
     * Returns all Sections belonging to a Course.
     *
     * @param course the Course
     * @return all Sections belonging to the Course
     */
    List<Section> getSectionsOfCourse(Course course);

}

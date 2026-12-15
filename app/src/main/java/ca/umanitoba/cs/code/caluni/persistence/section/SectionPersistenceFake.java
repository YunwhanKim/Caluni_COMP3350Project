package ca.umanitoba.cs.code.caluni.persistence.section;

import static ca.umanitoba.cs.code.caluni.utils.PersistenceUtils.checkListForNulls;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import ca.umanitoba.cs.code.caluni.model.Campus;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Instructor;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSource;
import ca.umanitoba.cs.code.caluni.persistence.datasource.DataSourceInitializationPackage;

public class SectionPersistenceFake implements SectionPersistence {

    private final List<Campus> campusBuffer = new ArrayList<>();
    private final List<Course> courseBuffer = new ArrayList<>();
    private final List<Instructor> instructorBuffer = new ArrayList<>();
    private final List<Section> sectionBuffer = new ArrayList<>();
    private final List<Semester> semesterBuffer = new ArrayList<>();

    private long idCounter = 1000000;
    private boolean initialized = false;

    @Override
    public void initialize(DataSource dataSource) {
        Objects.requireNonNull(dataSource, "Data source cannot be null");
        if (!initialized) {
            DataSourceInitializationPackage initPackage = dataSource.getPersistenceItems();
            insertCampus(initPackage.campusList());
            insertCourse(initPackage.courseList());
            insertInstructor(initPackage.instructorList());
            insertSemester(initPackage.semesterList());
            insertSection(initPackage.sectionList());
            initialized = true;
        }
    }

    @Override
    public List<Campus> getAllCampuses() {
        return campusBuffer;
    }

    @Override
    public List<Course> getAllCourses() {
        return courseBuffer;
    }

    @Override
    public List<Instructor> getAllInstructors() {
        return instructorBuffer;
    }

    @Override
    public List<Section> getAllSections() {
        return sectionBuffer;
    }

    @Override
    public List<Semester> getAllSemesters() {
        return semesterBuffer;
    }

    @Override
    public List<Course> getCoursesBySemester(Semester semester) {
        Objects.requireNonNull(semester, "Semester cannot be null");
        List<Course> result = new ArrayList<>();
        Set<Long> courseIds = new HashSet<>();
        for (Section section : sectionBuffer) {
            Course course = section.getCourse();
            if (section.getSemester().equals(semester) && courseIds.add(course.getId())) {
                result.add(course);
            }
        }
        return result;
    }

    @Override
    public List<Section> getSectionsBySemester(Semester semester) {
        Objects.requireNonNull(semester, "Semester cannot be null");
        List<Section> result = new ArrayList<>();
        for (Section s : sectionBuffer) {
            if (s.getSemester().equals(semester)) {
                result.add(s);
            }
        }
        return result;
    }

    @Override
    public List<Section> getSectionsOfCourse(Course course) {
        Objects.requireNonNull(course, "Course cannot be null");
        Long courseId = Objects.requireNonNull(course.getId(), "Course must have an ID");
        List<Section> result = new ArrayList<>();
        for (Section section : sectionBuffer) {
            if (courseId.equals(section.getCourse().getId())) {
                result.add(section);
            }
        }
        return result;
    }

    /*
        =========================
        Private helper functions
        =========================
     */

    private void insertCampus(List<Campus> campusList) {
        checkListForNulls(campusList);
        for (Campus c : campusList) {
            if (c.getId() == null) {
                c.setId(idCounter++);
            }
        }
        campusBuffer.addAll(campusList);
    }

    private void insertCourse(List<Course> courseList) {
        checkListForNulls(courseList);
        for (Course c : courseList) {
            if (c.getId() == null) {
                c.setId(idCounter++);
            }
        }
        courseBuffer.addAll(courseList);
    }

    private void insertInstructor(List<Instructor> instructorList) {
        checkListForNulls(instructorList);
        for (Instructor i : instructorList) {
            if (i.getId() == null) {
                i.setId(idCounter++);
            }
        }
        instructorBuffer.addAll(instructorList);
    }

    private void insertSection(List<Section> sectionList) {
        checkListForNulls(sectionList);
        for (Section s : sectionList) {
            if (s.getId() == null) {
                s.setId(idCounter++);
            }
        }
        sectionBuffer.addAll(sectionList);
    }

    private void insertSemester(List<Semester> semesterList) {
        checkListForNulls(semesterList);
        for (Semester s : semesterList) {
            if (s.getId() == null) {
                s.setId(idCounter++);
            }
        }
        semesterBuffer.addAll(semesterList);
    }

}

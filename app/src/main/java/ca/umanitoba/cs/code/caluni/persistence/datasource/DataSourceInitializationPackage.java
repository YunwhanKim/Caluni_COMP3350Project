package ca.umanitoba.cs.code.caluni.persistence.datasource;

import java.util.List;

import ca.umanitoba.cs.code.caluni.model.Campus;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Instructor;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;

/**
 * A record that contains NULL-IDed(!!!) objects retrieved from a DataSource.
 * Used to transfer objects from a DataSource to a SectionPersistence implementation.
 */
public record DataSourceInitializationPackage(
        List<Campus> campusList,
        List<Course> courseList,
        List<Instructor> instructorList,
        List<Section> sectionList,
        List<Semester> semesterList
) {
}

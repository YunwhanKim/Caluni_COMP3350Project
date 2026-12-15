package ca.umanitoba.cs.code.caluni.persistence.datasource;

import java.util.ArrayList;

import ca.umanitoba.cs.code.caluni.model.Campus;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Instructor;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;

/**
 * Empty DataSource that starts completely empty. Used for testing.
 */
public class DataSourceEmpty implements DataSource {

    @Override
    public DataSourceInitializationPackage getPersistenceItems() {
        return new DataSourceInitializationPackage(
                new ArrayList<Campus>(),
                new ArrayList<Course>(),
                new ArrayList<Instructor>(),
                new ArrayList<Section>(),
                new ArrayList<Semester>()
        );
    }
}

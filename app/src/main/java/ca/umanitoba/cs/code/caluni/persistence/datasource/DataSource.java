package ca.umanitoba.cs.code.caluni.persistence.datasource;

public interface DataSource {

    /**
     * @return a list of every course being offered in the current academic year, in all three semesters.
     */
    DataSourceInitializationPackage getPersistenceItems();
}

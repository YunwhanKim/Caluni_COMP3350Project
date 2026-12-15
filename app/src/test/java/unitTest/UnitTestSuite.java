package unitTest;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import unitTest.logic.fakes.AuthManagerTest;
import unitTest.persistence.fakes.*;
import unitTest.model.*;
import unitTest.logic.*;
import unitTest.persistence.datasource.DataSourceLocalTest;
import unitTest.utils.UtilTest;

/**
 * test suite so that we can run all test from here
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
        UserTest.class,
        CourseTest.class,
        CampusTest.class,
        SemesterTest.class,
        InstructorTest.class,
        SectionTest.class,
        UserLoginRegisterTest.class,
        SearchTest.class,
        AddClassTest.class,
        DropClassTest.class,
        DataSourceLocalTest.class,
        UtilTest.class,
        AuthManagerTest.class,
        UserPersistenceFakeTest.class,
        SectionPersistenceFakeTest.class,
        RegistrationPersistenceFakeTest.class
})
public class UnitTestSuite {
}

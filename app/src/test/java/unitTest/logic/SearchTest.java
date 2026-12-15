package unitTest.logic;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.time.LocalDate;
import java.util.List;

import ca.umanitoba.cs.code.caluni.logic.SearchManager;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistence;

public class SearchTest {
    private SectionPersistence sp;

    @Before
    public void setUp() {
        sp = mock(SectionPersistence.class);
    }

    /**
     * test searching courses offered in each semester
     */
    @Test
    public void testSearch() {
        Semester fall = new Semester("F2026");
        Semester winter = new Semester("W2027");
        Semester summer = new Semester("S2027");
        // fall course
        Course comp1000 = new Course(1000, "COMP", "Introductory Programming: Think Like a Computer", "", 0.0);
        Course comp3360 = new Course(3360, "COMP", "Machine Learning Concepts and Usage", "", 3.0);
        // winter course
        Course comp2452 = new Course(2452, "COMP", "Software Development 2", "", 3.0);
        Course comp3010 = new Course(3010, "COMP", "Distributed Computing", "", 3.0);
        // summer course
        Course comp2080 = new Course(2080, "COMP", "Algorithms: Design and Implementation", "", 3.0);
        Course comp2140 = new Course(2140, "COMP", "Data Structures: Analysis and Implementation", "", 3.0);

        when(sp.getAllSemesters()).thenReturn(List.of(fall, winter, summer));
        when(sp.getCoursesBySemester(fall)).thenReturn(List.of(comp1000, comp3360));
        when(sp.getCoursesBySemester(winter)).thenReturn(List.of(comp2452, comp3010));
        when(sp.getCoursesBySemester(summer)).thenReturn(List.of(comp2080, comp2140));

        SearchManager fallSearch = new SearchManager(sp, new Semester("F2026"));
        SearchManager winterSearch = new SearchManager(sp, new Semester("W2027"));
        SearchManager summerSearch = new SearchManager(sp, new Semester("S2027"));

        // each search should return the correct courses in the correct semester
        assertEquals(List.of(comp1000, comp3360), fallSearch.searchByName("comp"));
        assertEquals(List.of(comp2452, comp3010), winterSearch.searchByName("comp"));
        assertEquals(List.of(comp2080, comp2140), summerSearch.searchByName("comp"));

        // testing to see other way to search for courses
        assertEquals(List.of(comp3360), fallSearch.searchByName("comp 3360"));
        assertEquals(List.of(comp3360), fallSearch.searchByName("COMP 33"));
        assertEquals(List.of(comp3010), winterSearch.searchByName("distributed"));
        assertEquals(List.of(comp2140), summerSearch.searchByName("comp 2140"));
        assertTrue(fallSearch.searchByName("asd").isEmpty());
        assertTrue(fallSearch.searchByName(null).isEmpty());
        assertTrue(fallSearch.searchByName(" ").isEmpty());

        // verify interaction
        verify(sp, times(3)).getAllSemesters();
        verify(sp).getCoursesBySemester(same(fall));
        verify(sp).getCoursesBySemester(same(winter));
        verify(sp).getCoursesBySemester(same(summer));
    }

    /**
     * test searching when the semester is different
     */
    @Test
    public void testSearchInDifferentSemester() {

        Semester fall = new Semester("F2026");
        Semester winter = new Semester("W2027");
        Course comp3360 = new Course(3360, "COMP", "Machine Learning Concepts and Usage", "", 3.0);

        when(sp.getAllSemesters()).thenReturn(List.of(fall, winter));
        when(sp.getCoursesBySemester(fall)).thenReturn(List.of(comp3360)); //set comp 3360 to fall

        SearchManager searchManager = new SearchManager(sp, winter);

        // should return nothing because the semester is set to winter
        assertTrue(searchManager.searchByName("comp 3360").isEmpty());

        // verify interaction
        verify(sp).getAllSemesters();
        verify(sp, never()).getCoursesBySemester(fall);
        verify(sp).getCoursesBySemester(winter);
    }

    /**
     * testing to see if the search defaults to the current semester
     */
    @Test
    public void testSearchDefaultsToCurrentSemester() {

        Semester winter = new Semester("W2027");
        Semester summer = new Semester("S2027");
        Semester fall = new Semester("F2027");

        when(sp.getAllSemesters()).thenReturn(List.of(winter, summer, fall));

        // set some date for winter, summer, and fall
        LocalDate winterTime = LocalDate.of(2027, 2, 10);
        LocalDate summerTime = LocalDate.of(2027, 6, 10);
        LocalDate fallTime = LocalDate.of(2027, 11, 10);

        // then test if the SearchManager will be defaulted to the right semester
        try (MockedStatic<LocalDate> dates = mockStatic(LocalDate.class)) {
            dates.when(LocalDate::now).thenReturn(winterTime);
            new SearchManager(sp);
            verify(sp).getCoursesBySemester(same(winter));

            dates.when(LocalDate::now).thenReturn(summerTime);
            new SearchManager(sp);
            verify(sp).getCoursesBySemester(same(summer));

            dates.when(LocalDate::now).thenReturn(fallTime);
            new SearchManager(sp);
            verify(sp).getCoursesBySemester(same(fall));
        }
    }
}

package unitTest.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

import ca.umanitoba.cs.code.caluni.model.Semester;

public class SemesterTest {

    /**
     * test parsing the semester codes in the course catalog
     */
    @Test
    public void testCreateSemester() {
        Semester fall = new Semester("F2026");
        assertEquals(2026, fall.getYear());
        assertEquals(Semester.Season.FALL, fall.getSeason());
        assertEquals(Semester.Season.WINTER, new Semester("W2027").getSeason());
        assertEquals(Semester.Season.SUMMER, new Semester("S2027").getSeason());
    }

    /**
     * test matching a semester selected by the app to the semester stored in SQLite
     */
    @Test
    public void testSemesterEqualsByYearAndSeason() {
        Semester stored = new Semester("F2026");
        stored.setId(1L);

        assertEquals(Long.valueOf(1L), stored.getId());
        assertEquals(new Semester(2026, Semester.Season.FALL), stored);
        assertNotEquals(new Semester(2027, Semester.Season.FALL), stored);
        assertNotEquals(new Semester(2026, Semester.Season.WINTER), stored);
    }
}

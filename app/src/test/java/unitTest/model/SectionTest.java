package unitTest.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

import ca.umanitoba.cs.code.caluni.model.Campus;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Instructor;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;

public class SectionTest {

    /**
     * test section creation
     */
    @Test
    public void testCreateSection() {
        Course course = new Course(3350, "COMP", "comp stuff", "Programming stuff", 3.0);
        Instructor instructor = new Instructor("patrick", "chs");
        Campus campus = new Campus("M");
        Semester semester = new Semester("F2026");
        Section section = new Section(null, 12345, "A01", course, "2026-09-03", "2026-12-12",
                "MWF", "09:00", "09:50", instructor, campus, semester);

        assertEquals(12345, section.getCRN());
        assertEquals("A01", section.getCode());
        assertSame(course, section.getCourse());
        assertSame(instructor, section.getInstructor());
        assertSame(campus, section.getCampus());
        assertSame(semester, section.getSemester());
        assertEquals("2026-09-03", section.getStartDate());
        assertEquals("2026-12-12", section.getEndDate());
        assertEquals("MWF", section.getDaysOfWeek());
        assertEquals("09:00", section.getStartTime());
        assertEquals("09:50", section.getEndTime());
    }
}

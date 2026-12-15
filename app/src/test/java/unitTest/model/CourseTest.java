package unitTest.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import ca.umanitoba.cs.code.caluni.model.Course;

public class CourseTest {

    /**
     * test course creation
     */
    @Test
    public void testCreateCourse() {
        Course course = new Course(3350, "COMP", "comp stuff", "Programming stuff", 3.0);

        assertNull(course.getId());
        assertEquals("COMP", course.getCourseCode());
        assertEquals(3350, course.getCourseNumber());
        assertEquals("comp stuff", course.getName());
        assertEquals("Programming stuff", course.getDescription());
        assertEquals(3.0, course.getCreditHours(), 0.0);

        course.setId(1L);
        assertEquals(Long.valueOf(1), course.getId());
    }
}

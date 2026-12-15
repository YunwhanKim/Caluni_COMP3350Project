package unitTest.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import ca.umanitoba.cs.code.caluni.model.Instructor;

public class InstructorTest {

    /**
     * test instructor creation
     */
    @Test
    public void testCreateInstructor() {
        Instructor instructor = new Instructor("patrick", "ch");
        instructor.setId((long) 1);
        assertEquals(Long.valueOf(1), instructor.getId());
        assertEquals("patrick", instructor.getFirstName());
        assertEquals("ch", instructor.getLastName());
    }
}

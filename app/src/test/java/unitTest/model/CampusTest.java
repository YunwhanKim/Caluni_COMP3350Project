package unitTest.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import ca.umanitoba.cs.code.caluni.model.Campus;

public class CampusTest {

    /**
     * test campus object creation
     */
    @Test
    public void testCreateCampus() {
        Campus catalogCampus = new Campus("DE");
        assertEquals("DE", catalogCampus.getCode());
        assertEquals("Distance Education", catalogCampus.getName());

        Campus storedCampus = new Campus("M", "Main (Fort Garry & Bannatyne)");
        storedCampus.setId(2L);
        assertEquals(Long.valueOf(2), storedCampus.getId());
        assertEquals("M", storedCampus.getCode());
        assertEquals("Main (Fort Garry & Bannatyne)", storedCampus.getName());
    }
}

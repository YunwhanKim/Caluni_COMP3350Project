package unitTest.persistence.fakes;

import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistence;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistenceFake;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistenceTest;

public class SectionPersistenceFakeTest extends SectionPersistenceTest {

    @Override
    public SectionPersistence createSectionPersistence() {
        return new SectionPersistenceFake();
    }

}

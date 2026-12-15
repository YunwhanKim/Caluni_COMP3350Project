package unitTest.persistence.fakes;

import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistence;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistenceFake;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistenceTest;

public class RegistrationPersistenceFakeTest extends RegistrationPersistenceTest {

    @Override
    public RegistrationPersistence createRegistrationPersistence() {
        return new RegistrationPersistenceFake();
    }

}

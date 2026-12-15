package unitTest.persistence.fakes;

import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistence;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistenceFake;
import ca.umanitoba.cs.code.caluni.persistence.user.UserPersistenceTest;

public class UserPersistenceFakeTest extends UserPersistenceTest {

    @Override
    public UserPersistence createUserPersistence() {
        return new UserPersistenceFake();
    }

}

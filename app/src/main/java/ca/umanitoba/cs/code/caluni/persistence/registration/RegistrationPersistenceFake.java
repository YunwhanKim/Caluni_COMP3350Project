package ca.umanitoba.cs.code.caluni.persistence.registration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RegistrationPersistenceFake implements RegistrationPersistence {

    private final Map<Long, Set<Integer>> crnsByUser = new HashMap<>();

    @Override
    public void insertRegistration(long userId, int crn) {
        crnsByUser.computeIfAbsent(userId, id -> new LinkedHashSet<>()).add(crn);
    }

    @Override
    public boolean isRegistered(long userId, int crn) {
        return crnsOf(userId).contains(crn);
    }

    @Override
    public List<Integer> getRegisteredCrns(long userId) {
        return new ArrayList<>(crnsOf(userId));
    }

    @Override
    public void deleteRegistration(long userId, int crn) {
        Set<Integer> crns = crnsByUser.get(userId);
        if (crns != null) {
            crns.remove(crn);
        }

    }

    private Set<Integer> crnsOf(long userId) {
        return crnsByUser.getOrDefault(userId, Collections.emptySet());
    }

}
package ca.umanitoba.cs.code.caluni.logic;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.AlreadyRegisteredException;
import ca.umanitoba.cs.code.caluni.model.exceptions.ScheduleConflictException;
import ca.umanitoba.cs.code.caluni.persistence.registration.RegistrationPersistence;
import ca.umanitoba.cs.code.caluni.persistence.section.SectionPersistence;

//Manage classes on each users calendar
public class ScheduleManager {
    private final RegistrationPersistence registrations;
    private final SectionPersistence sectionPersistence;

    public ScheduleManager(RegistrationPersistence registrations, SectionPersistence sectionPersistence) {
        this.registrations = registrations;
        this.sectionPersistence = sectionPersistence;
    }

    //Add every section with this crn to the users calendar
    public void addClass(User user, int crn) {
        long userId = idOf(user);

        if (registrations.isRegistered(userId, crn)) {
            throw new AlreadyRegisteredException();
        }
        List<Section> allSections = sectionPersistence.getAllSections();
        List<Section> newSections = sectionsWithCrn(allSections, crn);
        if (newSections.isEmpty()) {
            throw new IllegalArgumentException("no section has CRN " + crn);
        }

        for (Section existing : scheduleFrom(allSections, userId)) {
            for (Section added : newSections) {
                if (ScheduleConflictChecker.overlaps(added, existing)) {
                    throw new ScheduleConflictException(existing.getCRN());
                }
            }
        }

        registrations.insertRegistration(userId, crn);
    }


    public void dropClass(User user, int crn) {
        long userId = idOf(user);

        if (!registrations.isRegistered(userId, crn)) {
            throw new IllegalArgumentException("user has not added CRN " + crn);
        }

        registrations.deleteRegistration(userId, crn);
    }

    public List<Section> getSchedule(User user) {
        return scheduleFrom(sectionPersistence.getAllSections(), idOf(user));
    }

    public Map<Integer, List<Section>> getMyClasses(User user) {
        long userId = idOf(user);
        List<Section> allSections = sectionPersistence.getAllSections();
        Map<Integer, List<Section>> classes = new LinkedHashMap<>();
        for (int crn : registrations.getRegisteredCrns(userId)) {
            classes.put(crn, sectionsWithCrn(allSections, crn));
        }
        return classes;
    }

    private List<Section> scheduleFrom(List<Section> allSections, long userId) {
        List<Integer> crns = registrations.getRegisteredCrns(userId);
        List<Section> schedule = new ArrayList<>();
        for (Section section : allSections) {
            if (crns.contains(section.getCRN())) {
                schedule.add(section);
            }
        }
        return schedule;
    }

    private static List<Section> sectionsWithCrn(List<Section> allSections, int crn) {
        List<Section> result = new ArrayList<>();
        for (Section section : allSections) {
            if (section.getCRN() == crn) {
                result.add(section);
            }
        }
        return result;
    }


    //Exception if the user or id is missing
    private static long idOf(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("user must be saved and have an id");
        }
        return user.getId();
    }

    public List<Section> getCourseSections(Course course) {
        return sectionPersistence.getSectionsOfCourse(course);
    }

    public List<Section> getSemesterSections(Semester semester) {
        return sectionPersistence.getSectionsBySemester(semester);
    }

}

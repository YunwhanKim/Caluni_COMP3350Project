package ca.umanitoba.cs.code.caluni.ui.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.stream.Collectors;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.application.Services;
import ca.umanitoba.cs.code.caluni.logic.ScheduleManager;
import ca.umanitoba.cs.code.caluni.logic.SearchManager;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.model.exceptions.AlreadyRegisteredException;
import ca.umanitoba.cs.code.caluni.model.exceptions.ScheduleConflictException;
import ca.umanitoba.cs.code.caluni.ui.adapters.SectionAdapter;

public class SectionSelectionFragment extends Fragment {

    public SectionSelectionFragment() {
        super(R.layout.fragment_section_selection);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Button backToSearchButton = view.findViewById(R.id.back_to_search);

        Bundle args = requireArguments();

        Course course = new Course(
                args.getLong("course_id"),
                args.getInt("course_number"),
                args.getString("course_code"),
                args.getString("course_name"),
                args.getString("course_description"),
                args.getDouble("credit_hours")
        );

        SectionAdapter sectionAdapter = new SectionAdapter(true);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_view_section);

        sectionAdapter.setSectionSelection(true);


        ScheduleManager scheduleManager = Services.getScheduleManager();
        User currentUser = Services.getAuthManager().getCurrentUser();
        SearchManager searchManager = Services.getSearchManager();


        List<Section> semesterSectionList = scheduleManager.getSemesterSections(searchManager.getCurrentSemester());
        List<Section> courseSectionList = scheduleManager.getCourseSections(course);

        List<Section> semesterCourseSectionList = semesterSectionList.stream()
                .filter(semesterSection ->
                        courseSectionList.stream().anyMatch(courseSection ->
                                courseSection.getId().equals(semesterSection.getId())))
                .collect(Collectors.toList());


        sectionAdapter.setSections(semesterCourseSectionList);


        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setVisibility(View.VISIBLE);
        recyclerView.setAdapter(sectionAdapter);

        backToSearchButton.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        sectionAdapter.setOnSectionSelectionListener(section -> {
            try {
                scheduleManager.addClass(currentUser, section.getCRN());
                android.widget.Toast.makeText(requireContext(), course.getCourseCode() + " " + course.getCourseNumber() + " added to calendar", android.widget.Toast.LENGTH_SHORT).show();
                requireActivity().getSupportFragmentManager().popBackStack();
            } catch (AlreadyRegisteredException e) {
                android.widget.Toast.makeText(requireContext(), course.getCourseCode() + " " + course.getCourseNumber() + " is already in your calendar", android.widget.Toast.LENGTH_SHORT).show();
            } catch (ScheduleConflictException e) {
                android.widget.Toast.makeText(requireContext(), "Schedule conflict when adding " + course.getCourseCode() + " " + course.getCourseNumber(), android.widget.Toast.LENGTH_SHORT).show();
            }

        });
    }
}

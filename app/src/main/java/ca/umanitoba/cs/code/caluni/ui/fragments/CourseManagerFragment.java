package ca.umanitoba.cs.code.caluni.ui.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.application.Services;
import ca.umanitoba.cs.code.caluni.logic.ScheduleManager;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.ui.adapters.SectionAdapter;

import androidx.recyclerview.widget.LinearLayoutManager;


import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CourseManagerFragment extends Fragment {
    public CourseManagerFragment() {
        super(R.layout.fragment_course_manager);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        RecyclerView recyclerView = view.findViewById(R.id.recycler_view_course_manager);
        TextView emptyScheduleText = view.findViewById(R.id.text_empty_schedule);


        ScheduleManager scheduleManager = Services.getScheduleManager();
        User currentUser = Services.getAuthManager().getCurrentUser();


        SectionAdapter sectionAdapter = new SectionAdapter(true);
        sectionAdapter.setCourseManagerFragment(true);

        updateCourseList(scheduleManager, sectionAdapter, recyclerView, currentUser, emptyScheduleText);


        sectionAdapter.setOnRemoveClickListener(section -> new AlertDialog.Builder(requireContext())
                .setTitle("Confirm removal")
                .setMessage("Are you sure you want to remove this course from your calendar?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    if (currentUser != null) {
                        try {
                            scheduleManager.dropClass(currentUser, section.getCRN());
                            android.widget.Toast.makeText(requireContext(), section.getCourse().getCourseCode() + " " + section.getCourse().getCourseNumber() + " removed from calendar", android.widget.Toast.LENGTH_SHORT).show();
                        } catch (IllegalArgumentException exception) {
                            System.out.println(exception.getMessage());
                        }
                    }
                    updateCourseList(scheduleManager, sectionAdapter, recyclerView, currentUser, emptyScheduleText);
                    dialog.dismiss();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show());

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setVisibility(View.VISIBLE);

    }

    public void updateCourseList(ScheduleManager scheduleManager, SectionAdapter sectionAdapter, RecyclerView recyclerView, User currentUser, TextView emptyScheduleText) {

        if (currentUser != null) {

            Map<Integer, List<Section>> userClasses = scheduleManager.getMyClasses(currentUser);

            List<Section> userClassList = userClasses.values().stream().flatMap(Collection::stream).sorted(Comparator
                    .comparing((Section s) -> s.getCourse().getCourseCode()).thenComparing(s -> s.getCourse().getCourseNumber()).thenComparing(Section::getCode)).collect(Collectors.toList());
            sectionAdapter.setSections(userClassList);
            recyclerView.setAdapter(sectionAdapter);


            if (userClassList.isEmpty()) {
                emptyScheduleText.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        }
    }

}

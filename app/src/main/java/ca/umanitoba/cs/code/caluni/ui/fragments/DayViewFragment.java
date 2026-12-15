package ca.umanitoba.cs.code.caluni.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.time.LocalTime;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.ui.adapters.SectionAdapter;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.application.Services;

public class DayViewFragment extends Fragment {

    private TextView textCurrentDay;
    private ImageButton btnPrevDay;
    private ImageButton btnNextDay;
    private RecyclerView recyclerDayClasses;

    private LocalDate currentDate;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMMM d, yyyy");
    private SectionAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_day_view, container, false);

        textCurrentDay = view.findViewById(R.id.text_date_summary);
        btnPrevDay = view.findViewById(R.id.btn_prev);
        btnNextDay = view.findViewById(R.id.btn_next);
        recyclerDayClasses = view.findViewById(R.id.recycler_day_classes);
        recyclerDayClasses.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new SectionAdapter(true);
        recyclerDayClasses.setAdapter(adapter);

        currentDate = LocalDate.now();
        if (getArguments() != null && getArguments().containsKey("selected_date")) {
            long epochDay = getArguments().getLong("selected_date");
            currentDate = LocalDate.ofEpochDay(epochDay);
        }

        updateDateText();

        btnPrevDay.setOnClickListener(v -> {
            currentDate = currentDate.minusDays(1);
            if (getParentFragment() instanceof CalendarFragment) {
                ((CalendarFragment) getParentFragment()).setSelectedDate(currentDate);
            }
            updateDateText();
        });

        btnNextDay.setOnClickListener(v -> {
            currentDate = currentDate.plusDays(1);
            if (getParentFragment() instanceof CalendarFragment) {
                ((CalendarFragment) getParentFragment()).setSelectedDate(currentDate);
            }
            updateDateText();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getParentFragment() instanceof CalendarFragment) {
            LocalDate activityDate = ((CalendarFragment) getParentFragment()).getSelectedDate();
            if (activityDate != null) {
                currentDate = activityDate;
                updateDateText();
            }
        }
    }

    private void updateDateText() {
        textCurrentDay.setText(currentDate.format(dateFormatter));

        List<Section> sectionsForDay = new ArrayList<>();
        if (getContext() != null) {

            User currentUser = Services.getAuthManager().getCurrentUser();
            if (currentUser != null) {
                List<Section> schedule = Services.getScheduleManager().getSchedule(currentUser);
                for (Section section : schedule) {
                    if (isSectionOnDate(section, currentDate)) {
                        sectionsForDay.add(section);
                    }
                }
            }
        }

        Collections.sort(sectionsForDay, (s1, s2) -> {
            if (s1.getStartTime() == null || s2.getStartTime() == null) return 0;
            LocalTime t1 = LocalTime.parse(s1.getStartTime());
            LocalTime t2 = LocalTime.parse(s2.getStartTime());
            return t1.compareTo(t2);
        });

        adapter.setSections(sectionsForDay);
    }

    private boolean isSectionOnDate(Section section, LocalDate date) {
        if (section.getStartDate() == null || section.getEndDate() == null || section.getDaysOfWeek() == null) {
            return false;
        }
        LocalDate start = LocalDate.parse(section.getStartDate());
        LocalDate end = LocalDate.parse(section.getEndDate());
        if (date.isBefore(start) || date.isAfter(end)) {
            return false;
        }
        String dayOfWeekStr = getDayOfWeekString(date.getDayOfWeek());
        return section.getDaysOfWeek().contains(dayOfWeekStr);
    }

    private String getDayOfWeekString(java.time.DayOfWeek dayOfWeek) {
        switch (dayOfWeek) {
            case MONDAY:
                return "M";
            case TUESDAY:
                return "T";
            case WEDNESDAY:
                return "W";
            case THURSDAY:
                return "R";
            case FRIDAY:
                return "F";
            case SATURDAY:
                return "S";
            case SUNDAY:
                return "U";
            default:
                return "NONE";
        }
    }
}
package ca.umanitoba.cs.code.caluni.ui.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kizitonwose.calendar.core.WeekDay;
import com.kizitonwose.calendar.core.WeekDayPosition;
import com.kizitonwose.calendar.core.Week;
import com.kizitonwose.calendar.view.WeekCalendarView;
import com.kizitonwose.calendar.view.WeekDayBinder;
import com.kizitonwose.calendar.view.ViewContainer;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Collections;
import java.time.LocalTime;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.ui.adapters.SectionAdapter;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.application.Services;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public class WeekViewFragment extends Fragment {

    private WeekCalendarView weekCalendarView;
    private TextView weekText;
    private RecyclerView recyclerWeekClasses;
    private WeekScheduleAdapter adapter;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
    private List<LocalDate> daysWithEvents = new ArrayList<>();
    private LocalDate currentDate = LocalDate.now();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_week_view, container, false);

        weekCalendarView = view.findViewById(R.id.weekCalendarView);
        weekText = view.findViewById(R.id.text_date_summary);

        recyclerWeekClasses = view.findViewById(R.id.recycler_week_classes);
        recyclerWeekClasses.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new WeekScheduleAdapter();
        recyclerWeekClasses.setAdapter(adapter);

        view.findViewById(R.id.btn_prev).setOnClickListener(v -> {
            currentDate = currentDate.minusWeeks(1);
            weekCalendarView.smoothScrollToWeek(currentDate);
        });

        view.findViewById(R.id.btn_next).setOnClickListener(v -> {
            currentDate = currentDate.plusWeeks(1);
            weekCalendarView.smoothScrollToWeek(currentDate);
        });

        setupCalendar();

        return view;
    }

    private void setupCalendar() {
        class DayViewContainer extends ViewContainer {
            final TextView textView;
            final View eventIndicator;

            public DayViewContainer(View view) {
                super(view);
                textView = view.findViewById(R.id.calendarDayText);
                eventIndicator = view.findViewById(R.id.eventIndicator);

                view.setOnClickListener(v -> {
                    if (textView.getTag() instanceof WeekDay) {
                        WeekDay day = (WeekDay) textView.getTag();
                        if (day.getPosition() == WeekDayPosition.RangeDate) {
                            if (getParentFragment() instanceof CalendarFragment) {
                                ((CalendarFragment) getParentFragment()).navigateToDayView(day.getDate());
                            }
                        }
                    }
                });
            }
        }

        weekCalendarView.setDayBinder(new WeekDayBinder<DayViewContainer>() {
            @NonNull
            @Override
            public DayViewContainer create(@NonNull View view) {
                return new DayViewContainer(view);
            }

            @Override
            public void bind(@NonNull DayViewContainer container, @NonNull WeekDay day) {
                container.textView.setTag(day);
                int dayOfMonth = day.getDate().getDayOfMonth();
                container.textView.setText(String.valueOf(dayOfMonth));

                if (day.getPosition() == WeekDayPosition.RangeDate) {
                    container.textView.setTextColor(Color.BLACK);
                    if (daysWithEvents.contains(day.getDate())) {
                        container.eventIndicator.setVisibility(View.VISIBLE);
                    } else {
                        container.eventIndicator.setVisibility(View.INVISIBLE);
                    }
                } else {
                    container.textView.setTextColor(Color.LTGRAY);
                    container.eventIndicator.setVisibility(View.INVISIBLE);
                }
            }
        });

        weekCalendarView.setWeekScrollListener(new Function1<Week, Unit>() {
            @Override
            public Unit invoke(Week week) {
                currentDate = week.getDays().get(0).getDate();
                LocalDate endOfWeek = week.getDays().get(week.getDays().size() - 1).getDate();
                String startStr = dateFormatter.format(currentDate);
                String endStr = dateFormatter.format(endOfWeek);
                weekText.setText(startStr + " - " + endStr + ", " + currentDate.getYear());
                fetchEventsForWeek(currentDate);
                return Unit.INSTANCE;
            }
        });

        LocalDate startDate = currentDate.minusWeeks(50);
        LocalDate endDate = currentDate.plusWeeks(50);
        DayOfWeek firstDayOfWeek = WeekFields.of(Locale.getDefault()).getFirstDayOfWeek();

        weekCalendarView.setup(startDate, endDate, firstDayOfWeek);
        weekCalendarView.scrollToWeek(currentDate);
    }

    private void fetchEventsForWeek(LocalDate date) {
        daysWithEvents.clear();
        List<ScheduleItem> weekItems = new ArrayList<>();

        if (getContext() != null) {

            User currentUser = Services.getAuthManager().getCurrentUser();
            if (currentUser != null) {
                List<Section> schedule = Services.getScheduleManager().getSchedule(currentUser);
                LocalDate startOfWeek = date;

                for (int i = 0; i < 7; i++) {
                    LocalDate d = startOfWeek.plusDays(i);
                    weekItems.add(new ScheduleItem(d));

                    List<Section> sectionsForDay = new ArrayList<>();

                    for (Section section : schedule) {
                        if (isSectionOnDate(section, d)) {
                            if (!daysWithEvents.contains(d)) {
                                daysWithEvents.add(d);
                            }
                            sectionsForDay.add(section);
                        }
                    }

                    Collections.sort(sectionsForDay, (s1, s2) -> {
                        if (s1.getStartTime() == null || s2.getStartTime() == null) return 0;
                        LocalTime t1 = LocalTime.parse(s1.getStartTime());
                        LocalTime t2 = LocalTime.parse(s2.getStartTime());
                        return t1.compareTo(t2);
                    });

                    for (Section s : sectionsForDay) {
                        weekItems.add(new ScheduleItem(s, d));
                    }
                }
            }
        }

        adapter.setItems(weekItems);
        weekCalendarView.notifyCalendarChanged();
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

    private static class ScheduleItem {
        static final int TYPE_HEADER = 0;
        static final int TYPE_SECTION = 1;
        int type;
        LocalDate date;
        Section section;

        ScheduleItem(LocalDate date) {
            this.type = TYPE_HEADER;
            this.date = date;
        }

        ScheduleItem(Section section, LocalDate date) {
            this.type = TYPE_SECTION;
            this.section = section;
            this.date = date;
        }
    }

    private class WeekScheduleAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private List<ScheduleItem> items = new ArrayList<>();
        private final DateTimeFormatter headerFormatter = DateTimeFormatter.ofPattern("EEEE (MMM d)");

        void setItems(List<ScheduleItem> items) {
            this.items = items;
            notifyDataSetChanged();
        }

        @Override
        public int getItemViewType(int position) {
            return items.get(position).type;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == ScheduleItem.TYPE_HEADER) {
                TextView tv = new TextView(parent.getContext());
                tv.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                tv.setPadding(48, 48, 48, 16);
                tv.setTextSize(16f);
                tv.setTypeface(null, android.graphics.Typeface.BOLD);
                tv.setTextColor(Color.parseColor("#00665C")); // caluni_teal
                return new RecyclerView.ViewHolder(tv) {
                };
            } else {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false);
                return new SectionAdapter.SectionViewHolder(view);
            }
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            ScheduleItem item = items.get(position);
            if (item.type == ScheduleItem.TYPE_HEADER) {
                TextView tv = (TextView) holder.itemView;
                tv.setText(item.date.format(headerFormatter));
            } else {
                SectionAdapter.SectionViewHolder sh = (SectionAdapter.SectionViewHolder) holder;

                String textCode = item.section.getCourse().getCourseCode() + " " + item.section.getCourse().getCourseNumber();
                String textTime = item.section.getStartTime() + " - " + item.section.getEndTime();

                sh.getTextCode().setText(textCode);
                sh.getTextDescription().setText(item.section.getCourse().getName());
                sh.getTextSectionNumber().setText(item.section.getCode());
                sh.getTextSectionNumber().setVisibility(View.VISIBLE);

                if (item.section.getStartTime() != null && item.section.getEndTime() != null) {
                    sh.getTextTime().setVisibility(View.VISIBLE);
                    sh.getTextTime().setText(textTime);
                } else {
                    sh.getTextTime().setVisibility(View.GONE);
                }

                View btn = sh.itemView.findViewById(R.id.button_add_course);
                if (btn != null) btn.setVisibility(View.GONE);
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }
}
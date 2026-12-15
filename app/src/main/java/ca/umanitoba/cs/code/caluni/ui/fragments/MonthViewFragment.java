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

import com.kizitonwose.calendar.core.CalendarDay;
import com.kizitonwose.calendar.core.CalendarMonth;
import com.kizitonwose.calendar.core.DayPosition;
import com.kizitonwose.calendar.view.CalendarView;
import com.kizitonwose.calendar.view.MonthDayBinder;
import com.kizitonwose.calendar.view.ViewContainer;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.application.Services;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public class MonthViewFragment extends Fragment {

    private CalendarView calendarView;
    private TextView monthYearText;
    private final DateTimeFormatter monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
    private List<LocalDate> daysWithEvents = new ArrayList<>();
    private YearMonth currentMonth = YearMonth.now();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_month_view, container, false);

        calendarView = view.findViewById(R.id.calendarView);
        monthYearText = view.findViewById(R.id.text_date_summary);

        view.findViewById(R.id.btn_prev).setOnClickListener(v -> {
            currentMonth = currentMonth.minusMonths(1);
            calendarView.smoothScrollToMonth(currentMonth);
        });

        view.findViewById(R.id.btn_next).setOnClickListener(v -> {
            currentMonth = currentMonth.plusMonths(1);
            calendarView.smoothScrollToMonth(currentMonth);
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

                // Add click listener to navigate to DayView on date click
                view.setOnClickListener(v -> {
                    if (textView.getTag() instanceof CalendarDay) {
                        CalendarDay day = (CalendarDay) textView.getTag();
                        if (day.getPosition() == DayPosition.MonthDate) {
                            if (getParentFragment() instanceof CalendarFragment) {
                                ((CalendarFragment) getParentFragment()).navigateToDayView(day.getDate());
                            }
                        }
                    }
                });
            }
        }

        calendarView.setDayBinder(new MonthDayBinder<DayViewContainer>() {
            @NonNull
            @Override
            public DayViewContainer create(@NonNull View view) {
                return new DayViewContainer(view);
            }

            @Override
            public void bind(@NonNull DayViewContainer container, @NonNull CalendarDay day) {
                container.textView.setTag(day);
                int dayOfMonth = day.getDate().getDayOfMonth();
                container.textView.setText(String.valueOf(dayOfMonth));

                if (day.getPosition() == DayPosition.MonthDate) {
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

        calendarView.setMonthScrollListener(new Function1<CalendarMonth, Unit>() {
            @Override
            public Unit invoke(CalendarMonth calendarMonth) {
                currentMonth = calendarMonth.getYearMonth();
                monthYearText.setText(monthYearFormatter.format(calendarMonth.getYearMonth()));
                fetchEventsForMonth(calendarMonth.getYearMonth());
                return Unit.INSTANCE;
            }
        });

        YearMonth firstMonth = currentMonth.minusMonths(10);
        YearMonth lastMonth = currentMonth.plusMonths(10);
        DayOfWeek firstDayOfWeek = WeekFields.of(Locale.getDefault()).getFirstDayOfWeek();

        calendarView.setup(firstMonth, lastMonth, firstDayOfWeek);
        calendarView.scrollToMonth(currentMonth);
    }

    private void fetchEventsForMonth(YearMonth yearMonth) {
        daysWithEvents.clear();

        if (getContext() != null) {

            User currentUser = Services.getAuthManager().getCurrentUser();
            if (currentUser != null) {
                List<Section> schedule = Services.getScheduleManager().getSchedule(currentUser);
                LocalDate startOfMonth = yearMonth.atDay(1);

                for (Section section : schedule) {
                    for (int i = 0; i < yearMonth.lengthOfMonth(); i++) {
                        LocalDate d = startOfMonth.plusDays(i);
                        if (isSectionOnDate(section, d)) {
                            if (!daysWithEvents.contains(d)) {
                                daysWithEvents.add(d);
                            }
                        }
                    }
                }
            }
        }
        calendarView.notifyCalendarChanged();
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
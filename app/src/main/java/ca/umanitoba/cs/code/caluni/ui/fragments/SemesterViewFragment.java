package ca.umanitoba.cs.code.caluni.ui.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.kizitonwose.calendar.core.CalendarDay;
import com.kizitonwose.calendar.core.DayPosition;
import com.kizitonwose.calendar.view.CalendarView;
import com.kizitonwose.calendar.view.MonthDayBinder;
import com.kizitonwose.calendar.view.ViewContainer;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.Locale;
import java.util.List;
import java.util.ArrayList;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.model.Semester;
import ca.umanitoba.cs.code.caluni.model.Section;
import ca.umanitoba.cs.code.caluni.model.User;
import ca.umanitoba.cs.code.caluni.application.Services;

public class SemesterViewFragment extends Fragment {

    private TextView textCurrentSemester;

    private TextView month1Title, month2Title, month3Title, month4Title;
    private CalendarView month1Calendar, month2Calendar, month3Calendar, month4Calendar;

    private Semester currentSemester;
    private final DateTimeFormatter monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
    private final List<LocalDate> semesterEventDates = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_semester_view, container, false);

        textCurrentSemester = view.findViewById(R.id.text_date_summary);
        ImageButton btnPrevSemester = view.findViewById(R.id.btn_prev);
        ImageButton btnNextSemester = view.findViewById(R.id.btn_next);

        month1Title = view.findViewById(R.id.month1_title);
        month2Title = view.findViewById(R.id.month2_title);
        month3Title = view.findViewById(R.id.month3_title);
        month4Title = view.findViewById(R.id.month4_title);

        month1Calendar = view.findViewById(R.id.month1_calendar);
        month2Calendar = view.findViewById(R.id.month2_calendar);
        month3Calendar = view.findViewById(R.id.month3_calendar);
        month4Calendar = view.findViewById(R.id.month4_calendar);

        LocalDate initialDate = LocalDate.now();
        if (getParentFragment() instanceof CalendarFragment) {
            LocalDate activityDate = ((CalendarFragment) getParentFragment()).getSelectedDate();
            if (activityDate != null) {
                initialDate = activityDate;
            }
        }
        currentSemester = getSemesterFromDate(initialDate);

        setupCalendarView(month1Calendar);
        setupCalendarView(month2Calendar);
        setupCalendarView(month3Calendar);
        setupCalendarView(month4Calendar);

        updateSemesterView();

        btnPrevSemester.setOnClickListener(v -> {
            currentSemester = getPrevSemester(currentSemester);
            updateSemesterView();
        });

        btnNextSemester.setOnClickListener(v -> {
            currentSemester = getNextSemester(currentSemester);
            updateSemesterView();
        });

        return view;
    }

    private void setupCalendarView(CalendarView calendarView) {
        class DayViewContainer extends ViewContainer {
            final TextView textView;
            final View eventIndicator;

            public DayViewContainer(View view) {
                super(view);
                textView = view.findViewById(R.id.calendarDayText);
                eventIndicator = view.findViewById(R.id.eventIndicator);

                view.setOnClickListener(v -> {
                    if (textView.getTag() instanceof CalendarDay day) {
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
                    if (semesterEventDates.contains(day.getDate())) {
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

        calendarView.setMonthScrollListener(calendarMonth -> {
            return kotlin.Unit.INSTANCE;
        });
    }

    private void updateSemesterView() {
        String seasonName = currentSemester.getSeason().name();
        String formattedSeason = seasonName.charAt(0) + seasonName.substring(1).toLowerCase();

        textCurrentSemester.setText(formattedSeason + " " + currentSemester.getYear());

        int startMonth = getStartMonthForSemester(currentSemester);
        int year = currentSemester.getYear();

        YearMonth m1 = YearMonth.of(year, startMonth);
        YearMonth m2 = YearMonth.of(year, startMonth + 1);
        YearMonth m3 = YearMonth.of(year, startMonth + 2);
        YearMonth m4 = YearMonth.of(year, startMonth + 3);

        month1Title.setText(monthYearFormatter.format(m1));
        month2Title.setText(monthYearFormatter.format(m2));
        month3Title.setText(monthYearFormatter.format(m3));
        month4Title.setText(monthYearFormatter.format(m4));

        DayOfWeek firstDayOfWeek = WeekFields.of(Locale.getDefault()).getFirstDayOfWeek();

        month1Calendar.setup(m1, m1, firstDayOfWeek);
        month2Calendar.setup(m2, m2, firstDayOfWeek);
        month3Calendar.setup(m3, m3, firstDayOfWeek);
        month4Calendar.setup(m4, m4, firstDayOfWeek);

        fetchEventsForSemester(m1, m4);
    }

    private void fetchEventsForSemester(YearMonth startMonth, YearMonth endMonth) {
        semesterEventDates.clear();

        if (getContext() != null) {

            User currentUser = Services.getAuthManager().getCurrentUser();
            if (currentUser != null) {
                List<Section> schedule = Services.getScheduleManager().getSchedule(currentUser);
                LocalDate start = startMonth.atDay(1);
                LocalDate end = endMonth.atEndOfMonth();

                for (Section section : schedule) {
                    LocalDate currentDate = start;
                    while (!currentDate.isAfter(end)) {
                        if (isSectionOnDate(section, currentDate)) {
                            if (!semesterEventDates.contains(currentDate)) {
                                semesterEventDates.add(currentDate);
                            }
                        }
                        currentDate = currentDate.plusDays(1);
                    }
                }
            }
        }
        month1Calendar.notifyCalendarChanged();
        month2Calendar.notifyCalendarChanged();
        month3Calendar.notifyCalendarChanged();
        month4Calendar.notifyCalendarChanged();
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

    private int getStartMonthForSemester(Semester semester) {
        if (semester.getSeason() == Semester.Season.FALL) return 9;
        if (semester.getSeason() == Semester.Season.WINTER) return 1;
        return 5;
    }

    private Semester getSemesterFromDate(LocalDate date) {
        int month = date.getMonthValue();
        int year = date.getYear();
        if (month >= 9) return new Semester(year, Semester.Season.FALL);
        if (month >= 5) return new Semester(year, Semester.Season.SUMMER);
        return new Semester(year, Semester.Season.WINTER);
    }

    private Semester getNextSemester(Semester semester) {
        if (semester.getSeason() == Semester.Season.WINTER) {
            return new Semester(semester.getYear(), Semester.Season.SUMMER);
        } else if (semester.getSeason() == Semester.Season.SUMMER) {
            return new Semester(semester.getYear(), Semester.Season.FALL);
        } else {
            return new Semester(semester.getYear() + 1, Semester.Season.WINTER);
        }
    }

    private Semester getPrevSemester(Semester semester) {
        if (semester.getSeason() == Semester.Season.FALL) {
            return new Semester(semester.getYear(), Semester.Season.SUMMER);
        } else if (semester.getSeason() == Semester.Season.SUMMER) {
            return new Semester(semester.getYear(), Semester.Season.WINTER);
        } else {
            return new Semester(semester.getYear() - 1, Semester.Season.FALL);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getParentFragment() instanceof CalendarFragment) {
            LocalDate activityDate = ((CalendarFragment) getParentFragment()).getSelectedDate();
            if (activityDate != null) {
                currentSemester = getSemesterFromDate(activityDate);
                updateSemesterView();
            }
        }
    }
}
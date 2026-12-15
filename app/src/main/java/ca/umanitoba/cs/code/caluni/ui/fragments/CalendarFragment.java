package ca.umanitoba.cs.code.caluni.ui.fragments;


import android.os.Bundle;
import android.view.View;


import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.time.LocalDate;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.ui.adapters.CalendarPageAdaptor;

public class CalendarFragment extends Fragment {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private CalendarPageAdaptor pageAdapter;
    private LocalDate selectedDate = LocalDate.now();

    public LocalDate getSelectedDate() {
        return selectedDate;
    }

    public void setSelectedDate(LocalDate date) {
        this.selectedDate = date;
    }

    public CalendarFragment() {
        super(R.layout.fragment_calendar);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        tabLayout = view.findViewById(R.id.calendarTabLayout);
        viewPager = view.findViewById(R.id.calendarViewPager);

        pageAdapter = new CalendarPageAdaptor(this);
        viewPager.setAdapter(pageAdapter);

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("Day");
                            break;
                        case 1:
                            tab.setText("Week");
                            break;
                        case 2:
                            tab.setText("Month");
                            break;
                        case 3:
                            tab.setText("Semester");
                            break;
                    }
                }
        ).attach();

        viewPager.setCurrentItem(1, false);
    }

    public void navigateToDayView(LocalDate date) {
        this.selectedDate = date;
        viewPager.setCurrentItem(0, true);
    }
}

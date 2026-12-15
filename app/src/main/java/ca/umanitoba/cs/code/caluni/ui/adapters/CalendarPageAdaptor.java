package ca.umanitoba.cs.code.caluni.ui.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import ca.umanitoba.cs.code.caluni.ui.fragments.DayViewFragment;
import ca.umanitoba.cs.code.caluni.ui.fragments.MonthViewFragment;
import ca.umanitoba.cs.code.caluni.ui.fragments.SemesterViewFragment;
import ca.umanitoba.cs.code.caluni.ui.fragments.WeekViewFragment;

public class CalendarPageAdaptor extends FragmentStateAdapter {

    public CalendarPageAdaptor(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new DayViewFragment();
            case 1:
                return new WeekViewFragment();
            case 2:
                return new MonthViewFragment();
            case 3:
                return new SemesterViewFragment();
            default:
                return new DayViewFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}
package ca.umanitoba.cs.code.caluni.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.application.Services;
import ca.umanitoba.cs.code.caluni.logic.SearchManager;
import ca.umanitoba.cs.code.caluni.model.Course;
import ca.umanitoba.cs.code.caluni.ui.adapters.CourseAdapter;

public class SearchCourseFragment extends Fragment {

    public SearchCourseFragment() {
        super(R.layout.fragment_course_search);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        EditText searchInput;
        TextView textView;
        RecyclerView recyclerView;

        searchInput = view.findViewById(R.id.edit_search_keyword);
        recyclerView = view.findViewById(R.id.recycler_view_courses);
        textView = view.findViewById(R.id.search_hint_text);

        SearchManager searchManager = Services.getSearchManager();


        CourseAdapter courseAdapter = new CourseAdapter(course -> {
            Bundle args = new Bundle();
            args.putLong("course_id", course.getId());
            args.putInt("course_number", course.getCourseNumber());
            args.putString("course_code", course.getCourseCode());
            args.putString("course_name", course.getName());
            args.putString("course_description", course.getDescription());
            args.putDouble("credit_hours", course.getCreditHours());

            SectionSelectionFragment sectionSelectionFragment = new SectionSelectionFragment();
            sectionSelectionFragment.setArguments(args);

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.flFragment, sectionSelectionFragment)
                    .addToBackStack(null)
                    .commit();
        });


        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(courseAdapter);


        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence searchInput, int i, int i1, int i2) {
                textView.setVisibility(View.GONE);
                List<Course> searchResult = searchManager.searchByName(searchInput.toString().trim());
                courseAdapter.setCourses(searchResult);
                recyclerView.setVisibility(View.VISIBLE);
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });


        ImageButton exitButton = view.findViewById(R.id.button_exit_search);
        exitButton.setOnClickListener(v -> {
            recyclerView.setVisibility(View.GONE);
            searchInput.setText("");
            textView.setVisibility(View.VISIBLE);
        });

    }

}

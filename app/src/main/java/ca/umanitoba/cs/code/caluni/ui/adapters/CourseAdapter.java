package ca.umanitoba.cs.code.caluni.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.model.Course;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    private List<Course> courseList = new ArrayList<>();
    private final OnCourseAddClickListener addClickListener;

    public interface OnCourseAddClickListener {
        void onAddClicked(Course course);
    }

    public CourseAdapter(OnCourseAddClickListener listener) {
        this.addClickListener = listener;
    }

    public void setCourses(List<Course> courses) {
        this.courseList = courses;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item layout for the RecyclerView
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        // Bind course data to the UI elements in the current row
        Course course = courseList.get(position);
        String textCodeStr = course.getCourseCode() + " " + course.getCourseNumber();

        holder.textCode.setText(textCodeStr);
        holder.textDescription.setText(course.getName());

    }

    @Override
    public int getItemCount() {
        return courseList == null ? 0 : courseList.size();
    }

    public class CourseViewHolder extends RecyclerView.ViewHolder {

        TextView textCode;
        TextView textDescription;

        public CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            // Cache references to the UI components
            textCode = itemView.findViewById(R.id.text_course_code);
            textDescription = itemView.findViewById(R.id.text_course_description);

            Button addButton = itemView.findViewById(R.id.button_add_course);
            if (addButton != null) {
                addButton.setVisibility(View.VISIBLE);
                addButton.setOnClickListener(v -> {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && addClickListener != null) {
                        addClickListener.onAddClicked(courseList.get(position));
                    }
                });
            }
        }
    }
}
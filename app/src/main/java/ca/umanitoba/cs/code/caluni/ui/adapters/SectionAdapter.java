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
import ca.umanitoba.cs.code.caluni.model.Section;

public class SectionAdapter extends RecyclerView.Adapter<SectionAdapter.SectionViewHolder> {

    private List<Section> sectionList = new ArrayList<>();
    private final boolean showTime;


    public interface OnCourseRemoveClickListener {
        void onRemoveClicked(Section section);
    }

    public interface OnSectionSelectionListener {
        void onAddSectionClicked(Section section);
    }

    private OnSectionSelectionListener sectionSelectionListener;
    private OnCourseRemoveClickListener removeClickListener;


    public SectionAdapter(boolean showTime) {
        this.showTime = showTime;
    }

    public void setSections(List<Section> sections) {
        this.sectionList = sections;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false);
        return new SectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SectionViewHolder holder, int position) {
        Section section = sectionList.get(position);

        String courseCode = section.getCourse().getCourseCode() + " " + section.getCourse().getCourseNumber();
        String courseTime = section.getStartTime() + " - " + section.getEndTime();

        holder.textCode.setText(courseCode);
        holder.textDescription.setText(section.getCourse().getName());
        holder.textSectionNumber.setText(section.getCode());
        holder.textSectionNumber.setVisibility(View.VISIBLE);


        if (showTime) {
            holder.textDescription.setVisibility(View.VISIBLE);
            if (section.getStartTime() != null && section.getEndTime() != null) {
                holder.textTime.setVisibility(View.VISIBLE);
                holder.textTime.setText(courseTime);
            } else {
                holder.textTime.setVisibility(View.GONE);
            }
        } else {
            holder.textDescription.setVisibility(View.GONE);
            holder.textTime.setVisibility(View.GONE);
        }

        if (isCourseManagerFragment) {
            holder.removeButton.setVisibility(View.VISIBLE);
            holder.removeButton.setOnClickListener(view -> {
                if (removeClickListener != null) {
                    removeClickListener.onRemoveClicked(section);
                }
            });
        }

        if (isSectionSelectionFragment) {
            holder.addButton.setVisibility(View.VISIBLE);
            if (sectionSelectionListener != null) {
                holder.addButton.setOnClickListener(v ->
                        sectionSelectionListener.onAddSectionClicked(section)
                );
            }
        }
    }

    @Override
    public int getItemCount() {
        return sectionList == null ? 0 : sectionList.size();
    }

    public static class SectionViewHolder extends RecyclerView.ViewHolder {

        TextView textCode;


        TextView textDescription;
        TextView textTime;


        TextView textSectionNumber;
        Button addButton;

        Button removeButton;


        public SectionViewHolder(@NonNull View itemView) {
            super(itemView);
            textCode = itemView.findViewById(R.id.text_course_code);
            textDescription = itemView.findViewById(R.id.text_course_description);
            textTime = itemView.findViewById(R.id.text_course_time);
            textSectionNumber = itemView.findViewById(R.id.text_course_section);
            addButton = itemView.findViewById(R.id.button_add_course);
            removeButton = itemView.findViewById(R.id.button_remove_course);

        }


        public TextView getTextCode() {
            return textCode;
        }

        public TextView getTextDescription() {
            return textDescription;
        }

        public TextView getTextTime() {
            return textTime;
        }

        public TextView getTextSectionNumber() {
            return textSectionNumber;
        }
    }

    private boolean isCourseManagerFragment = false;
    private boolean isSectionSelectionFragment = false;

    public void setSectionSelection(boolean value) {
        isSectionSelectionFragment = value;
    }


    public void setCourseManagerFragment(boolean value) {
        this.isCourseManagerFragment = value;
    }

    public void setOnRemoveClickListener(OnCourseRemoveClickListener listener) {
        this.removeClickListener = listener;
    }

    public void setOnSectionSelectionListener(OnSectionSelectionListener listener) {
        this.sectionSelectionListener = listener;
    }

}
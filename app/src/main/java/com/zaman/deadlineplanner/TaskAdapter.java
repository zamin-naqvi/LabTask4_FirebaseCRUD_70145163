package com.zaman.deadlineplanner;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskListener {
        void onTaskClick(StudyTask task, int position);

        void onTaskLongClick(StudyTask task, int position);
    }

    private final List<StudyTask> tasks;
    private final OnTaskListener listener;

    public TaskAdapter(List<StudyTask> tasks, OnTaskListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view, tasks, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(tasks.get(position));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        private final MaterialCardView card;
        private final TextView tvTitle;
        private final TextView tvType;
        private final TextView tvCourse;
        private final TextView tvDue;
        private final TextView tvStatus;
        private final ImageView icCourse;
        private final ImageView icDue;

        TaskViewHolder(@NonNull View itemView, List<StudyTask> tasks, OnTaskListener listener) {
            super(itemView);
            card = itemView.findViewById(R.id.cardTask);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvType = itemView.findViewById(R.id.tvType);
            tvCourse = itemView.findViewById(R.id.tvCourse);
            tvDue = itemView.findViewById(R.id.tvDue);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            icCourse = itemView.findViewById(R.id.icCourse);
            icDue = itemView.findViewById(R.id.icDue);

            itemView.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) listener.onTaskClick(tasks.get(position), position);
            });
            itemView.setOnLongClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) return false;
                listener.onTaskLongClick(tasks.get(position), position);
                return true;
            });
        }

        void bind(StudyTask task) {
            Context c = itemView.getContext();
            boolean done = AddEditActivity.STATUS_DONE.equals(task.getStatus());
            tvTitle.setText(task.getTitle());
            tvCourse.setText(task.getCourse());
            tvDue.setText(c.getString(R.string.due_date) + " " + task.getDueDate());
            tvType.setText(task.getType());

            int bg;
            int fg;
            String type = task.getType() == null ? "" : task.getType();
            switch (type) {
                case "Quiz":
                    bg = R.color.type_quiz_bg;
                    fg = R.color.type_quiz_fg;
                    break;
                case "Project":
                    bg = R.color.type_project_bg;
                    fg = R.color.type_project_fg;
                    break;
                case "Exam":
                    bg = R.color.type_exam_bg;
                    fg = R.color.type_exam_fg;
                    break;
                default:
                    bg = R.color.type_assignment_bg;
                    fg = R.color.type_assignment_fg;
                    break;
            }
            if (done) {
                bg = R.color.type_done_bg;
                fg = R.color.type_done_fg;
            }
            tvType.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(c, bg)));
            tvType.setTextColor(ContextCompat.getColor(c, fg));

            int ink = ContextCompat.getColor(c, done ? R.color.ink_done : R.color.ink);
            int ink2 = ContextCompat.getColor(c, done ? R.color.ink_done : R.color.ink_2);
            card.setCardBackgroundColor(ContextCompat.getColor(c, done ? R.color.card_done : R.color.card));
            tvTitle.setTextColor(ink);
            tvCourse.setTextColor(ink2);
            tvDue.setTextColor(ink2);
            icCourse.setImageTintList(ColorStateList.valueOf(ink2));
            icDue.setImageTintList(ColorStateList.valueOf(ink2));
            if (done) {
                tvStatus.setText("\u2713 " + c.getString(R.string.done));
                tvStatus.setTextColor(ContextCompat.getColor(c, R.color.done));
            } else {
                tvStatus.setText("\u25CF " + c.getString(R.string.pending));
                tvStatus.setTextColor(ContextCompat.getColor(c, R.color.pending));
            }
        }
    }
}

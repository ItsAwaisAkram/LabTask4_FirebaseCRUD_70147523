package com.example.uoldeadlineplanner;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskClickListener {
        void onTaskClick(StudyTask task);
    }

    private final List<StudyTask> taskList;
    private final OnTaskClickListener listener;

    public TaskAdapter(List<StudyTask> taskList, OnTaskClickListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        StudyTask task = taskList.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvCourseAndDate.setText(task.getCourseCode() + " • Due: " + task.getDueDate());
        String status = task.isCompleted() ? "Completed" : "Pending";
        holder.tvStatusPriority.setText("Priority: " + task.getPriority() + " • " + status);
        holder.itemView.setOnClickListener(v -> listener.onTaskClick(task));
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCourseAndDate, tvStatusPriority;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCourseAndDate = itemView.findViewById(R.id.tvCourseAndDate);
            tvStatusPriority = itemView.findViewById(R.id.tvStatusPriority);
        }
    }
}
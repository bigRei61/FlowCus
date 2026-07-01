package ph.edu.todolist_clone;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import ph.edu.todolist_clone.database.AppDatabase;
import ph.edu.todolist_clone.database.Task;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private OnTaskClickListener listener;

    public TaskAdapter(List<Task> taskList, OnTaskClickListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    public void setTasks(List<Task> tasks) {
        this.taskList = tasks;
        notifyDataSetChanged();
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
        Task task = taskList.get(position);

        holder.tvTaskName.setText(task.task);
        holder.tvDeadline.setText(task.deadline);

        // Card click to edit
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onTaskClick(task);
        });

        // Priority bar color and label
        switch (task.priority) {
            case 3:
                holder.priorityBar.setBackgroundColor(Color.parseColor("#FF5252"));
                holder.tvPriorityLabel.setText("H");
                holder.tvPriorityLabel.setTextColor(Color.parseColor("#FF5252"));
                break;
            case 2:
                holder.priorityBar.setBackgroundColor(Color.parseColor("#FFA726"));
                holder.tvPriorityLabel.setText("M");
                holder.tvPriorityLabel.setTextColor(Color.parseColor("#FFA726"));
                break;
            default:
                holder.priorityBar.setBackgroundColor(Color.parseColor("#fbff98"));
                holder.tvPriorityLabel.setText("L");
                holder.tvPriorityLabel.setTextColor(Color.parseColor("#fbff98"));
                break;
        }

        // Apply visual state on bind
        holder.taskCheckbox.setOnCheckedChangeListener(null);
        holder.taskCheckbox.setChecked(task.status == 1);

        if (task.status == 1) {
            holder.itemView.setAlpha(0.4f);
            holder.tvTaskName.setPaintFlags(holder.tvTaskName.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.itemView.setAlpha(1f);
            holder.tvTaskName.setPaintFlags(holder.tvTaskName.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
        }

        holder.taskCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                holder.itemView.animate().alpha(0.4f).setDuration(300);
                holder.tvTaskName.setPaintFlags(holder.tvTaskName.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);

                String completedDate = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                        .format(new java.util.Date());

                AppDatabase db = AppDatabase.getInstance(holder.itemView.getContext());
                new Thread(() -> db.taskDao().updateStatusWithDate(task.taskID, 1, completedDate)).start();

                // Grant or deduct EXP
                ExpManager.onTaskCompleted(holder.itemView.getContext(), task);

            } else {
                holder.itemView.animate().alpha(1f).setDuration(300);
                holder.tvTaskName.setPaintFlags(holder.tvTaskName.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));

                AppDatabase db = AppDatabase.getInstance(holder.itemView.getContext());
                new Thread(() -> db.taskDao().updateStatusWithDate(task.taskID, 0, null)).start();

                // Reverse EXP
                ExpManager.onTaskUncompleted(holder.itemView.getContext(), task);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList == null ? 0 : taskList.size();
    }

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTaskName, tvDeadline, tvPriorityLabel;
        View priorityBar;
        RadioButton taskCheckbox;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTaskName      = itemView.findViewById(R.id.tvTaskName);
            tvDeadline      = itemView.findViewById(R.id.tvDeadline);
            priorityBar     = itemView.findViewById(R.id.priorityBar);
            taskCheckbox    = itemView.findViewById(R.id.taskCheckbox);
            tvPriorityLabel = itemView.findViewById(R.id.tvPriorityLabel);
        }
    }
}
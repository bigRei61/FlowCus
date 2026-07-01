package ph.edu.todolist_clone;

import android.content.Context;

import ph.edu.todolist_clone.database.AppDatabase;
import ph.edu.todolist_clone.database.RankHelper;
import ph.edu.todolist_clone.database.Task;
import ph.edu.todolist_clone.database.User;

public class ExpManager {

    // Call this when a task is completed
    public static void onTaskCompleted(Context context, Task task) {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(context);
            User user = db.userDao().getUserSync();
            if (user == null) return;

            // Check if task is late
            boolean isLate = isTaskLate(task);

            if (isLate) {
                // Deduct exp and increment late count
                int deduction = RankHelper.getExpDeduction(task.priority);
                db.userDao().deductExpAndIncrementLate(user.userID, deduction);
                db.taskDao().updateTaskIsLate(task.taskID, true);
            } else {
                // Add exp and increment completed count
                int reward = RankHelper.getExpReward(task.priority);
                db.userDao().addExpAndIncrementCompleted(user.userID, reward);
            }

            db.userDao().decrementPending(user.userID);
        }).start();
    }

    // Call this when a task is unchecked
    // Fix onTaskUncompleted
    public static void onTaskUncompleted(Context context, Task task) {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(context);
            User user = db.userDao().getUserSync();
            if (user == null) return;

            boolean wasLate = task.isLate;
            if (wasLate) {
                // reverse the deduction — add exp back
                int deduction = Math.abs(RankHelper.getExpDeduction(task.priority));
                db.userDao().addExp(user.userID, deduction);
                // also reset isLate flag on the task
                db.taskDao().updateTaskIsLate(task.taskID, false);
            } else {
                // reverse the reward — remove exp
                int reward = RankHelper.getExpReward(task.priority);
                db.userDao().addExp(user.userID, -reward);
            }

            db.userDao().incrementPending(user.userID);
        }).start();
    }

    // Check if task deadline has passed
    private static boolean isTaskLate(Task task) {
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.util.Date deadline = sdf.parse(task.deadline);
            java.util.Date today = new java.util.Date();
            return deadline != null && today.after(deadline);
        } catch (Exception e) {
            return false;
        }
    }
}
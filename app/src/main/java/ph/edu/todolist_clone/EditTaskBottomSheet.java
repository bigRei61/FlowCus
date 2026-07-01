package ph.edu.todolist_clone;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.Calendar;

import ph.edu.todolist_clone.database.AppDatabase;
import ph.edu.todolist_clone.database.Task;

public class EditTaskBottomSheet extends BottomSheetDialogFragment {

    private Task task;

    public EditTaskBottomSheet(Task task) {
        this.task = task;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_edit_task, container, false);

        EditText editTaskName       = view.findViewById(R.id.editTaskName);
        RadioGroup editCategoryGroup = view.findViewById(R.id.editCategoryGroup);
        RadioGroup editPriorityGroup = view.findViewById(R.id.editPriorityGroup);
        Button btnEditDate           = view.findViewById(R.id.btnEditDate);
        Button btnApply              = view.findViewById(R.id.btnApply);
        LinearLayout btnDeleteTask   = view.findViewById(R.id.btnDeleteTask);

        // Pre-fill existing values
        editTaskName.setText(task.task);
        btnEditDate.setText(task.deadline);
        final String[] selectedDate = {task.deadline};

        // Pre-select category
        switch (task.category) {
            case "work":     editCategoryGroup.check(R.id.editCatWork); break;
            case "home":     editCategoryGroup.check(R.id.editCatHome); break;
            default:         editCategoryGroup.check(R.id.editCatPersonal); break;
        }

        // Pre-select priority
        switch (task.priority) {
            case 3: editPriorityGroup.check(R.id.editPriority3); break;
            case 2: editPriorityGroup.check(R.id.editPriority2); break;
            default: editPriorityGroup.check(R.id.editPriority1); break;
        }

        // Date picker
        btnEditDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            new DatePickerDialog(requireContext(),
                    (datePicker, y, m, d) -> {
                        selectedDate[0] = y + "-" + String.format("%02d", m + 1) + "-" + String.format("%02d", d);
                        btnEditDate.setText(selectedDate[0]);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        // Delete task (soft delete)
        btnDeleteTask.setOnClickListener(v -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            new Thread(() -> db.taskDao().softDelete(task.taskID)).start();
            Toast.makeText(getContext(), "Task deleted", Toast.LENGTH_SHORT).show();
            dismiss();
        });

        // Apply changes
        btnApply.setOnClickListener(v -> {
            String updatedTask = editTaskName.getText().toString().trim();

            if (updatedTask.isEmpty()) {
                Toast.makeText(getContext(), "Task cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get category
            int catID = editCategoryGroup.getCheckedRadioButtonId();
            String category = "personal";
            if (catID == R.id.editCatWork)      category = "work";
            else if (catID == R.id.editCatHome) category = "home";

            // Get priority
            int priID = editPriorityGroup.getCheckedRadioButtonId();
            int priority = 1;
            if (priID == R.id.editPriority3)      priority = 3;
            else if (priID == R.id.editPriority2) priority = 2;

            String finalCategory = category;
            int finalPriority = priority;

            AppDatabase db = AppDatabase.getInstance(requireContext());
            new Thread(() -> db.taskDao().updateTask(
                    task.taskID, updatedTask, selectedDate[0], finalCategory, finalPriority
            )).start();

            Toast.makeText(getContext(), "Task updated!", Toast.LENGTH_SHORT).show();
            dismiss();
        });

        return view;
    }
}
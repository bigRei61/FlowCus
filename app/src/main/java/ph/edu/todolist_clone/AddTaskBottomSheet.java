package ph.edu.todolist_clone;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.Calendar;

import ph.edu.todolist_clone.database.AppDatabase;
import ph.edu.todolist_clone.database.Task;

public class AddTaskBottomSheet extends BottomSheetDialogFragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_add_task, container, false);

        EditText inputTask       = view.findViewById(R.id.inputTask);
        RadioGroup categoryGroup = view.findViewById(R.id.categoryGroup);
        RadioGroup priorityGroup = view.findViewById(R.id.priorityGroup);
        Button btnPickDate       = view.findViewById(R.id.btnPickDate);
        Button btnAddTask        = view.findViewById(R.id.btnAddTask);

        final String[] selectedDate = {""};

        // Date picker
        btnPickDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            new DatePickerDialog(requireContext(),
                    (datePicker, y, m, d) -> {
                        selectedDate[0] = y + "-" + String.format("%02d", m + 1) + "-" + String.format("%02d", d);
                        btnPickDate.setText(selectedDate[0]);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        // Add task
        btnAddTask.setOnClickListener(v -> {
            String taskText = inputTask.getText().toString().trim();

            if (taskText.isEmpty()) {
                Toast.makeText(getContext(), "Please enter a task", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedDate[0].isEmpty()) {
                Toast.makeText(getContext(), "Please pick a deadline", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get category
            int catID = categoryGroup.getCheckedRadioButtonId();
            String category = "personal";
            if (catID == R.id.catWork)          category = "work";
            else if (catID == R.id.catHome)     category = "home";
            else if (catID == R.id.catPersonal) category = "personal";

            // Get priority
            int priID = priorityGroup.getCheckedRadioButtonId();
            int priority = 1;
            if (priID == R.id.priority2)      priority = 2;
            else if (priID == R.id.priority3) priority = 3;

            // Insert task
            Task newTask     = new Task();
            newTask.task     = taskText;
            newTask.category = category;
            newTask.priority = priority;
            newTask.deadline = selectedDate[0];
            newTask.status   = 0;
            newTask.isLate   = false;

            AppDatabase db = AppDatabase.getInstance(requireContext());
            new Thread(() -> db.taskDao().insert(newTask)).start();

            Toast.makeText(getContext(), "Task added!", Toast.LENGTH_SHORT).show();
            dismiss();
        });

        return view;
    }
}
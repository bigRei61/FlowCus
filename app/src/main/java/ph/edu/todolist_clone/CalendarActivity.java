package ph.edu.todolist_clone;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CalendarView;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import ph.edu.todolist_clone.database.AppDatabase;

public class CalendarActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    ImageButton calBars;
    FloatingActionButton actionBut;
    CalendarView calendarView;
    RecyclerView calendarTasksView;
    TextView tvMonthYear;
    TaskAdapter taskAdapter;
    AppDatabase db;
    BottomNavigationView nav;
    NavigationView calSidebarNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        db = AppDatabase.getInstance(this);

        // Link views FIRST before calling setupSidebarLinks
        drawerLayout      = findViewById(R.id.calendarDrawerLayout);
        calBars           = findViewById(R.id.bars);
        calendarView      = findViewById(R.id.calendarView);
        calendarTasksView = findViewById(R.id.calendarTasksView);
        tvMonthYear       = findViewById(R.id.tvMonthYear);
        nav               = findViewById(R.id.nav_calendar);
        calSidebarNav     = findViewById(R.id.calSidebarNav);
        actionBut         = findViewById(R.id.actionBut);

        // Setup sidebar AFTER calSidebarNav is initialized
        setupSidebarLinks();

        // Setup RecyclerView
        calendarTasksView.setLayoutManager(new LinearLayoutManager(this));
        taskAdapter = new TaskAdapter(new ArrayList<>(), task -> {
            EditTaskBottomSheet editSheet = new EditTaskBottomSheet(task);
            editSheet.show(getSupportFragmentManager(), "EditTaskBottomSheet");
        });
        calendarTasksView.setAdapter(taskAdapter);

        // Load today's tasks by default
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        loadTasksForDate(today);
        updateMonthLabel(new Date().getTime());

        // Calendar date change
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            String selectedDate = year + "-" + String.format("%02d", month + 1) + "-" + String.format("%02d", dayOfMonth);
            loadTasksForDate(selectedDate);
            updateMonthLabel(calendarView.getDate());
        });

        // Sidebar toggle
        calBars.setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(GravityCompat.START))
                drawerLayout.closeDrawer(GravityCompat.START);
            else
                drawerLayout.openDrawer(GravityCompat.START);
        });

        calSidebarNav.setNavigationItemSelectedListener(item -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Add task button
        actionBut.setOnClickListener(v -> {
            AddTaskBottomSheet bottomSheet = new AddTaskBottomSheet();
            bottomSheet.show(getSupportFragmentManager(), "AddTaskBottomSheet");
        });

        // Bottom nav
        nav.setSelectedItemId(R.id.nav_calendar);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return true;
        });
    }

    private void loadTasksForDate(String date) {
        db.taskDao().getTasksByDate(date).observe(this, tasks -> {
            taskAdapter.setTasks(tasks);
        });
    }

    private void updateMonthLabel(long timeInMillis) {
        String month = new SimpleDateFormat("MMMM", Locale.getDefault()).format(new Date(timeInMillis));
        tvMonthYear.setText(month);
    }

    private void setupSidebarLinks() {
        View headerView = calSidebarNav.getHeaderView(0);

        headerView.findViewById(R.id.linkFacebook).setOnClickListener(v ->
                openUrl("https://www.facebook.com"));

        headerView.findViewById(R.id.linkInstagram).setOnClickListener(v ->
                openUrl("https://www.instagram.com"));

        headerView.findViewById(R.id.linkTwitter).setOnClickListener(v ->
                openUrl("https://www.twitter.com"));

        headerView.findViewById(R.id.linkSettings).setOnClickListener(v -> {
            // handle settings
        });
    }

    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url));
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START))
            drawerLayout.closeDrawer(GravityCompat.START);
        else
            super.onBackPressed();
    }
}

package ph.edu.todolist_clone;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import ph.edu.todolist_clone.database.AppDatabase;
import ph.edu.todolist_clone.database.User;

public class MainActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    ImageButton bars;
    FloatingActionButton actionBut;
    BottomNavigationView nav;
    NavigationView sidebarNav;
    RecyclerView tasksView;
    TaskAdapter taskAdapter;
    AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);

        // Link views
        drawerLayout = findViewById(R.id.drawerLayout);
        bars         = findViewById(R.id.bars);
        actionBut    = findViewById(R.id.actionBut);
        nav          = findViewById(R.id.nav_home); 
        sidebarNav   = findViewById(R.id.sidebarNav);
        tasksView    = findViewById(R.id.tasksView);

        setupSidebarLinks();

        // Create default user if none exists
        new Thread(() -> {
            User user = db.userDao().getUserSync();
            if (user == null) {
                User newUser = new User();
                newUser.userName = "Player";
                newUser.exp = 0;
                newUser.taskCompletedCount = 0;
                newUser.pendingTasksCount = 0;
                newUser.lateTaskCount = 0;
                newUser.workCount = 0;
                newUser.homeCount = 0;
                newUser.personalCount = 0;
                db.userDao().insert(newUser);
            }
        }).start();

        // Setup RecyclerView
        tasksView.setLayoutManager(new LinearLayoutManager(this));
        taskAdapter = new TaskAdapter(new java.util.ArrayList<>(), task -> {
            EditTaskBottomSheet editSheet = new EditTaskBottomSheet(task);
            editSheet.show(getSupportFragmentManager(), "EditTaskBottomSheet");
        });
        tasksView.setAdapter(taskAdapter);

        // Observe tasks
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(new java.util.Date());
        db.taskDao().getTasksForToday(today).observe(this, tasks -> {
            taskAdapter.setTasks(tasks);
        });

        // Sidebar toggle
        bars.setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(GravityCompat.START))
                drawerLayout.closeDrawer(GravityCompat.START);
            else
                drawerLayout.openDrawer(GravityCompat.START);
        });

        // Sidebar item clicks
        sidebarNav.setNavigationItemSelectedListener(item -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Add task button
        actionBut.setOnClickListener(v -> {
            AddTaskBottomSheet bottomSheet = new AddTaskBottomSheet();
            bottomSheet.show(getSupportFragmentManager(), "AddTaskBottomSheet");
        });

        // Bottom nav
        nav.setSelectedItemId(R.id.nav_home);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_calendar) {
                startActivity(new Intent(MainActivity.this, ph.edu.todolist_clone.CalendarActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, ph.edu.todolist_clone.ProfileActivity.class));
                return true;
            } else if (id == R.id.nav_home) {
                return true;
            }
            return false;
        });
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START))
            drawerLayout.closeDrawer(GravityCompat.START);
        else
            super.onBackPressed();
    }

    private void setupSidebarLinks() {
        View headerView = sidebarNav.getHeaderView(0);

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
}

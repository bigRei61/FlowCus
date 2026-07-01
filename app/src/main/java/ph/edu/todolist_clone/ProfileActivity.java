package ph.edu.todolist_clone;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import java.util.Objects;

import ph.edu.todolist_clone.database.AppDatabase;
import ph.edu.todolist_clone.database.RankHelper;

public class ProfileActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    ImageButton bars;
    BottomNavigationView nav;
    NavigationView profileSidebarNav;
    AppDatabase db;

    TextView tvRankName, tvCompletedCount, tvLateCount,
            tvPendingCount, tvExpPoints, tvWorkCount,
            tvHomeCount, tvPersonalCount;

    ImageView ivRankBadge;
    CircularProgressView circularProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = AppDatabase.getInstance(this);

        // Link views
        drawerLayout      = findViewById(R.id.profileDrawerLayout);
        bars              = findViewById(R.id.bars);
        nav               = findViewById(R.id.nav_home);
        profileSidebarNav = findViewById(R.id.profileSidebarNav);
        tvRankName        = findViewById(R.id.tvRankName);
        tvCompletedCount  = findViewById(R.id.tvCompletedCount);
        tvLateCount       = findViewById(R.id.tvLateCount);
        tvPendingCount    = findViewById(R.id.tvPendingCount);
        tvExpPoints       = findViewById(R.id.tvExpPoints);
        tvWorkCount       = findViewById(R.id.tvWorkCount);
        tvHomeCount       = findViewById(R.id.tvHomeCount);
        tvPersonalCount   = findViewById(R.id.tvPersonalCount);
        circularProgress  = findViewById(R.id.circularProgress);
        ivRankBadge       = findViewById(R.id.ivRankBadge);

        setupSidebarLinks();

        // Observe today's pending tasks
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(new java.util.Date());
        db.taskDao().getTasksForToday(today).observe(this, tasks -> {
            int unfinished = 0;
            for (ph.edu.todolist_clone.database.Task task : tasks) {
                if (task.status == 0) unfinished++;
            }
            tvPendingCount.setText(String.valueOf(unfinished));
        });


        // Observe category counts
        db.taskDao().getAllTasks().observe(this, tasks -> {
            int workC = 0, homeC = 0, personalC = 0;
            for (ph.edu.todolist_clone.database.Task task : tasks) {
                if (task.status == 1) { // only count completed tasks
                    if ("work".equalsIgnoreCase(task.category))     workC++;
                    else if ("home".equalsIgnoreCase(task.category))     homeC++;
                    else if ("personal".equalsIgnoreCase(task.category)) personalC++;
                }
            }
            tvWorkCount.setText(String.valueOf(workC));
            tvHomeCount.setText(String.valueOf(homeC));
            tvPersonalCount.setText(String.valueOf(personalC));
        });

        // Observe user data
        db.userDao().getUser().observe(this, user -> {
            if (user == null) return;

            tvCompletedCount.setText(String.valueOf(user.taskCompletedCount));
            tvLateCount.setText(String.valueOf(user.lateTaskCount));

            // Set rank
            String rank = RankHelper.getRank(user.exp);
            tvRankName.setText(rank.toUpperCase());
            ivRankBadge.setImageResource(getRankImage(rank));

            // Set EXP display and circular progress
            int maxExp = getMaxExpForRank(user.exp);
            int minExp = getMinExpForRank(user.exp);
            int expInRank = user.exp - minExp;
            int rangeSize = maxExp - minExp;
            float progressPercent = (rangeSize > 0) ? ((float) expInRank / rangeSize) * 100f : 100f;

            tvExpPoints.setText(user.exp + "/" + maxExp);
            circularProgress.setProgress(progressPercent);
        });

        // Sidebar toggle
        bars.setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(GravityCompat.START))
                drawerLayout.closeDrawer(GravityCompat.START);
            else
                drawerLayout.openDrawer(GravityCompat.START);
        });

        profileSidebarNav.setNavigationItemSelectedListener(item -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Bottom nav
        nav.setSelectedItemId(R.id.nav_profile);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_calendar) {
                startActivity(new Intent(this, CalendarActivity.class));
                return true;
            }
            return true;
        });
    }

    private int getRankImage(String rank) {
        switch (rank.toLowerCase()) {
            case "disciplined": return R.drawable.discplined;
            case "efficient":   return R.drawable.efficient;
            case "elite":       return R.drawable.elite;
            case "flowmaster":  return R.drawable.flowmaster;
            case "focused":     return R.drawable.focused;
            case "strategic":   return R.drawable.stretegic;
            default:            return R.drawable.rookie;
        }
    }

    private int getMaxExpForRank(int exp) {
        if (exp <= 100)      return 100;
        else if (exp <= 200) return 200;
        else if (exp <= 300) return 300;
        else if (exp <= 400) return 400;
        else if (exp <= 500) return 500;
        else if (exp <= 600) return 600;
        else                 return exp + 100;
    }

    private int getMinExpForRank(int exp) {
        if (exp <= 100)      return 0;
        else if (exp <= 200) return 101;
        else if (exp <= 300) return 201;
        else if (exp <= 400) return 301;
        else if (exp <= 500) return 401;
        else if (exp <= 600) return 501;
        else                 return 601;
    }

    private void setupSidebarLinks() {
        View headerView = profileSidebarNav.getHeaderView(0);
        if (headerView == null) return;

        View fbLink = headerView.findViewById(R.id.linkFacebook);
        if (fbLink != null) fbLink.setOnClickListener(v -> openUrl("https://www.facebook.com"));

        View igLink = headerView.findViewById(R.id.linkInstagram);
        if (igLink != null) igLink.setOnClickListener(v -> openUrl("https://www.instagram.com"));

        View twitterLink = headerView.findViewById(R.id.linkTwitter);
        if (twitterLink != null) twitterLink.setOnClickListener(v -> openUrl("https://www.twitter.com"));

        View settingsLink = headerView.findViewById(R.id.linkSettings);
        if (settingsLink != null) settingsLink.setOnClickListener(v -> {
            // handle settings
        });
    }

    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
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
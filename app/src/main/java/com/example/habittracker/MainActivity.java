package com.example.habittracker;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;
import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private HabitAdapter adapter;
    private HabitDao habitDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NotificationHelper.createNotificationChannel(this);

        habitDao = new HabitDao(this);

        recyclerView = findViewById(R.id.recyclerViewHabits);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fab = findViewById(R.id.fabAddHabit);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddHabitActivity.class);
            startActivity(intent);
        });

        loadHabits();
    }

    private void loadHabits() {
        List<Habit> habits = habitDao.getAllHabits();
        List<HabitWithProgress> habitsWithProgress = new ArrayList<>();
        for (Habit habit : habits) {
            String endDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            String startDate = getWeekStart(endDate);
            int completedCount = habitDao.getHabitCompletionCountForWeek(habit.getId(), startDate, endDate);
            habitsWithProgress.add(new HabitWithProgress(habit, completedCount));
        }

        adapter = new HabitAdapter(this, habitsWithProgress, habitWithProgress -> {
            Intent intent = new Intent(MainActivity.this, HabitDetailActivity.class);
            intent.putExtra("HABIT_ID", habitWithProgress.getHabit().getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    private String getWeekStart(String currentDate) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        try {
            cal.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(currentDate));
        } catch (java.text.ParseException e) {
            e.printStackTrace();
        }
        cal.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
    }


    private String getPeriodDisplayText(String period) {
        switch (period) {
            case "daily":
                return "день";
            case "weekly":
                return "неделю";
            case "monthly":
                return "месяц";
            default:
                return "период";
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHabits();
    }
}
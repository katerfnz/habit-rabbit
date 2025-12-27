package com.example.habittracker;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HabitDetailActivity extends AppCompatActivity {

    private TextView textViewTitle;
    private TextView textViewTarget;
    private TextView textViewProgress;
    private Button buttonMarkDone;
    private Button buttonEdit;
    private Button buttonDelete;

    private HabitDao habitDao;
    private long habitId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_habit_detail);

        habitId = getIntent().getLongExtra("HABIT_ID", -1);
        if (habitId == -1) {
            finish();
            return;
        }

        habitDao = new HabitDao(this);

        textViewTitle = findViewById(R.id.textViewDetailTitle);
        textViewTarget = findViewById(R.id.textViewDetailTarget);
        textViewProgress = findViewById(R.id.textViewDetailProgress);
        buttonMarkDone = findViewById(R.id.buttonMarkDone);
        buttonEdit = findViewById(R.id.buttonEdit);
        buttonDelete = findViewById(R.id.buttonDelete);

        loadHabitDetails();

        buttonMarkDone.setOnClickListener(v -> markHabitDone());

        buttonEdit.setOnClickListener(v -> {
            Intent intent = new Intent(HabitDetailActivity.this, EditHabitActivity.class);
            intent.putExtra("HABIT_ID", habitId);
            startActivity(intent);
        });

        buttonDelete.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    private void loadHabitDetails() {
        Habit habit = getHabitById(habitId);
        if (habit != null) {
            textViewTitle.setText(habit.getTitle());
            textViewTarget.setText("Цель: " + habit.getTarget() + " раз в " + getPeriodDisplayText(habit.getPeriod()));

            String endDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            String startDate = getStartOfPeriod(endDate, habit.getPeriod());

            int completedCount = habitDao.getHabitCompletionCountForPeriod(habitId, habit.getPeriod(), startDate, endDate);
            textViewProgress.setText("Выполнено: " + completedCount + "/" + habit.getTarget());
        }
    }

    private Habit getHabitById(long id) {
        for (Habit h : habitDao.getAllHabits()) {
            if (h.getId() == id) {
                return h;
            }
        }
        return null;
    }

    private void markHabitDone() {
        Habit habit = getHabitById(habitId);
        if (habit == null) {
            Toast.makeText(this, "Ошибка загрузки привычки", Toast.LENGTH_SHORT).show();
            return;
        }

        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String startDate = getStartOfPeriod(date, habit.getPeriod());

        int completedCount = habitDao.getHabitCompletionCountForPeriod(habitId, habit.getPeriod(), startDate, date);

        if (completedCount >= habit.getTarget()) {
            Toast.makeText(this, "Цель в этом периоде уже достигнута!", Toast.LENGTH_SHORT).show();
            return;
        }

        long result = habitDao.markHabitDone(habitId, date, 1);

        if (result != -1) {
            Toast.makeText(this, "Привычка отмечена на сегодня!", Toast.LENGTH_SHORT).show();
            loadHabitDetails();
        } else {
            Toast.makeText(this, "Ошибка при сохранении", Toast.LENGTH_SHORT).show();
        }
    }

    private String getStartOfPeriod(String currentDate, String period) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        try {
            cal.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(currentDate));
        } catch (java.text.ParseException e) {
            e.printStackTrace();
        }

        switch (period) {
            case "daily":
                // Оставляем ту же дату
                break;
            case "weekly":
                cal.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY);
                break;
            case "monthly":
                cal.set(java.util.Calendar.DAY_OF_MONTH, 1);
                break;
        }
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

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Удалить привычку?")
                .setMessage("Вы уверены, что хотите удалить эту привычку? Это действие нельзя отменить.")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    habitDao.deleteHabit(habitId);
                    Toast.makeText(HabitDetailActivity.this, "Привычка удалена", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}
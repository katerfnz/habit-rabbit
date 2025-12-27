package com.example.habittracker;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class EditHabitActivity extends AppCompatActivity {

    private EditText editTextEditTitle;
    private EditText editTextEditTarget;
    private Spinner spinnerEditPeriod;
    private TextView textViewEditSelectedTime;
    private Button buttonEditPickTime;
    private Button buttonSaveEdit;
    private Button buttonCancelEdit;

    private HabitDao habitDao;
    private long habitId;
    private String selectedTime = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_habit);

        habitId = getIntent().getLongExtra("HABIT_ID", -1);
        if (habitId == -1) {
            finish();
            return;
        }

        habitDao = new HabitDao(this);

        editTextEditTitle = findViewById(R.id.editTextEditTitle);
        editTextEditTarget = findViewById(R.id.editTextEditTarget);
        spinnerEditPeriod = findViewById(R.id.spinnerEditPeriod);
        textViewEditSelectedTime = findViewById(R.id.textViewEditSelectedTime);
        buttonEditPickTime = findViewById(R.id.buttonEditPickTime);
        buttonSaveEdit = findViewById(R.id.buttonSaveEdit);
        buttonCancelEdit = findViewById(R.id.buttonCancelEdit);



        loadHabitData();

        buttonEditPickTime.setOnClickListener(v -> showTimePickerDialog());
        buttonSaveEdit.setOnClickListener(v -> saveEditedHabit());
        buttonCancelEdit.setOnClickListener(v -> finish());
    }

    private void loadHabitData() {
        Habit habit = getHabitById(habitId);
        if (habit != null) {
            editTextEditTitle.setText(habit.getTitle());
            editTextEditTarget.setText(String.valueOf(habit.getTarget()));

            // Установим период
            String period = habit.getPeriod();
            String periodText = period.equals("daily") ? "Ежедневно" : period.equals("weekly") ? "Еженедельно" : "Ежемесячно";
            ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerEditPeriod.getAdapter();
            int spinnerPosition = adapter.getPosition(periodText);
            spinnerEditPeriod.setSelection(spinnerPosition);

            // Установим время уведомления
            if (habit.getNotificationTime() != null) {
                selectedTime = habit.getNotificationTime();
                textViewEditSelectedTime.setText("Время уведомления: " + selectedTime);
            } else {
                textViewEditSelectedTime.setText("Время уведомления: не установлено");
            }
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

    private void showTimePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, selectedHour, selectedMinute) -> {
                    selectedTime = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute);
                    textViewEditSelectedTime.setText("Время уведомления: " + selectedTime);
                },
                hour, minute, true);

        timePickerDialog.show();
    }

    private void saveEditedHabit() {
        String title = editTextEditTitle.getText().toString().trim();
        String targetStr = editTextEditTarget.getText().toString().trim();
        String period = spinnerEditPeriod.getSelectedItem().toString();
        String periodCode = period.equals("Ежедневно") ? "daily" : period.equals("Еженедельно") ? "weekly" : "monthly";

        if (title.isEmpty() || targetStr.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        int target = Integer.parseInt(targetStr);

        // Отменим старое напоминание
        ReminderHelper.cancelReminder(this, habitId);

        boolean isUpdated = habitDao.updateHabit(habitId, title, target, periodCode, selectedTime);

        if (isUpdated) {
            if (selectedTime != null) {
                ReminderHelper.setReminder(this, habitId, selectedTime, title);
            }
            Toast.makeText(this, "Привычка обновлена", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Ошибка при обновлении", Toast.LENGTH_SHORT).show();
        }
    }
}
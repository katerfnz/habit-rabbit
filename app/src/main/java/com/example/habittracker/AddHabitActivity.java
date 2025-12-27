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

public class AddHabitActivity extends AppCompatActivity {

    private EditText editTextTitle;
    private EditText editTextTarget;
    private Spinner spinnerPeriod;
    private TextView textViewSelectedTime;
    private Button buttonPickTime;
    private Button buttonSave;

    private HabitDao habitDao;
    private String selectedTime = null; // для хранения выбранного времени

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);

        habitDao = new HabitDao(this);

        editTextTitle = findViewById(R.id.editTextTitle);
        editTextTarget = findViewById(R.id.editTextTarget);
        spinnerPeriod = findViewById(R.id.spinnerPeriod);
        textViewSelectedTime = findViewById(R.id.textViewSelectedTime);
        buttonPickTime = findViewById(R.id.buttonPickTime);
        buttonSave = findViewById(R.id.buttonSave);

        buttonPickTime.setOnClickListener(v -> showTimePickerDialog());
        buttonSave.setOnClickListener(v -> saveHabit());
    }

    private void showTimePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, selectedHour, selectedMinute) -> {
                    selectedTime = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute);
                    textViewSelectedTime.setText("Время уведомления: " + selectedTime);
                },
                hour, minute, true);

        timePickerDialog.show();
    }

    private void saveHabit() {
        String title = editTextTitle.getText().toString().trim();
        String targetStr = editTextTarget.getText().toString().trim();
        String period = spinnerPeriod.getSelectedItem().toString();
        String periodCode = period.equals("Ежедневно") ? "daily" : period.equals("Еженедельно") ? "weekly" : "monthly";

        if (title.isEmpty() || targetStr.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }


        if (spinnerPeriod.getSelectedItem() == null) {
            Toast.makeText(this, "Выберите период выполнения", Toast.LENGTH_SHORT).show();
            return;
        }

        int target = Integer.parseInt(targetStr);

        String createdAt = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        long id = habitDao.insertHabit(title, target, periodCode, "#FF5733", selectedTime, createdAt);

        if (id != -1) {
            if (selectedTime != null) {
                ReminderHelper.setReminder(this, id, selectedTime, title);
            }
            Toast.makeText(this, "Привычка добавлена", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Ошибка при добавлении", Toast.LENGTH_SHORT).show();
        }
    }
}
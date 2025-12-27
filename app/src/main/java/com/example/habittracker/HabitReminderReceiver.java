package com.example.habittracker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class HabitReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String habitTitle = intent.getStringExtra("habit_title");
        String message = "Пора выполнить привычку: " + habitTitle;
        NotificationHelper.showNotification(context, "Напоминание", message);
    }
}

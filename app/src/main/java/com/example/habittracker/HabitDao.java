package com.example.habittracker;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class HabitDao {

    private HabitDbHelper dbHelper;

    public HabitDao(Context context) {
        dbHelper = new HabitDbHelper(context);
    }

    public long insertHabit(String title, int target, String period, String color, String notificationTime, String createdAt) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.HabitEntry.COLUMN_TITLE, title);
        values.put(HabitContract.HabitEntry.COLUMN_TARGET, target);
        values.put(HabitContract.HabitEntry.COLUMN_PERIOD, period); // <-- Новое
        values.put(HabitContract.HabitEntry.COLUMN_COLOR, color);
        values.put(HabitContract.HabitEntry.COLUMN_NOTIFICATION_TIME, notificationTime);
        values.put(HabitContract.HabitEntry.COLUMN_CREATED_AT, createdAt);

        return db.insert(HabitContract.HabitEntry.TABLE_NAME, null, values);
    }

    public List<Habit> getAllHabits() {
        List<Habit> habits = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                HabitContract.HabitEntry.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                null
        );

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry._ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_TITLE));
                int target = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_TARGET));
                String period = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_PERIOD)); // <-- Обязательно
                String color = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_COLOR));
                String notificationTime = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NOTIFICATION_TIME));
                String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_CREATED_AT));

                habits.add(new Habit(id, title, target, period, color, notificationTime, createdAt)); // <-- 7 аргументов
            } while (cursor.moveToNext());
        }
        cursor.close();
        return habits;
    }

    public void deleteHabit(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(HabitContract.HabitEntry.TABLE_NAME,
                HabitContract.HabitEntry._ID + " = ?",
                new String[]{String.valueOf(id)});
    }


    public boolean updateHabit(long id, String title, int target, String period, String notificationTime) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.HabitEntry.COLUMN_TITLE, title);
        values.put(HabitContract.HabitEntry.COLUMN_TARGET, target);
        values.put(HabitContract.HabitEntry.COLUMN_PERIOD, period);
        values.put(HabitContract.HabitEntry.COLUMN_NOTIFICATION_TIME, notificationTime);

        int rowsAffected = db.update(
                HabitContract.HabitEntry.TABLE_NAME,
                values,
                HabitContract.HabitEntry._ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        return rowsAffected > 0;
    }

    // НОВОЕ: Метод для отметки выполнения привычки
    public long markHabitDone(long habitId, String date, int completed) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.LogEntry.COLUMN_HABIT_ID, habitId);
        values.put(HabitContract.LogEntry.COLUMN_DATE, date);
        values.put(HabitContract.LogEntry.COLUMN_COMPLETED, completed);

        return db.insert(HabitContract.LogEntry.TABLE_NAME, null, values);
    }

    // НОВОЕ: Метод для получения количества выполнений за неделю
    public int getHabitCompletionCountForWeek(long habitId, String startDate, String endDate) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = { "COUNT(*) as count" };
        String selection = HabitContract.LogEntry.COLUMN_HABIT_ID + " = ? AND " +
                HabitContract.LogEntry.COLUMN_DATE + " BETWEEN ? AND ? AND " +
                HabitContract.LogEntry.COLUMN_COMPLETED + " = 1";
        String[] selectionArgs = { String.valueOf(habitId), startDate, endDate };

        Cursor cursor = db.query(
                HabitContract.LogEntry.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public boolean updateHabit(long id, String title, int target, String notificationTime) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.HabitEntry.COLUMN_TITLE, title);
        values.put(HabitContract.HabitEntry.COLUMN_TARGET, target);
        values.put(HabitContract.HabitEntry.COLUMN_NOTIFICATION_TIME, notificationTime);

        int rowsAffected = db.update(
                HabitContract.HabitEntry.TABLE_NAME,
                values,
                HabitContract.HabitEntry._ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        return rowsAffected > 0;
    }

    public int getHabitCompletionCountForToday(long habitId, String date) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = { "COUNT(*) as count" };
        String selection = HabitContract.LogEntry.COLUMN_HABIT_ID + " = ? AND " +
                HabitContract.LogEntry.COLUMN_DATE + " = ? AND " +
                HabitContract.LogEntry.COLUMN_COMPLETED + " = 1";
        String[] selectionArgs = { String.valueOf(habitId), date };

        Cursor cursor = db.query(
                HabitContract.LogEntry.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getHabitCompletionCountForPeriod(long habitId, String period, String startDate, String endDate) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = { "COUNT(*) as count" };
        String selection = HabitContract.LogEntry.COLUMN_HABIT_ID + " = ? AND " +
                HabitContract.LogEntry.COLUMN_DATE + " BETWEEN ? AND ? AND " +
                HabitContract.LogEntry.COLUMN_COMPLETED + " = 1";
        String[] selectionArgs = { String.valueOf(habitId), startDate, endDate };

        Cursor cursor = db.query(
                HabitContract.LogEntry.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
}
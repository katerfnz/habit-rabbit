package com.example.habittracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class HabitDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "HabitTracker.db";
    private static final int DATABASE_VERSION = 1;

    public HabitDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Создание таблицы привычек
        final String SQL_CREATE_HABITS_TABLE = "CREATE TABLE " +
                HabitContract.HabitEntry.TABLE_NAME + " (" +
                HabitContract.HabitEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                HabitContract.HabitEntry.COLUMN_TITLE + " TEXT NOT NULL, " +
                HabitContract.HabitEntry.COLUMN_TARGET + " INTEGER NOT NULL, " +
                HabitContract.HabitEntry.COLUMN_PERIOD + " TEXT NOT NULL, " + // <-- Обязательно
                HabitContract.HabitEntry.COLUMN_COLOR + " TEXT, " +
                HabitContract.HabitEntry.COLUMN_NOTIFICATION_TIME + " TEXT, " +
                HabitContract.HabitEntry.COLUMN_CREATED_AT + " TEXT" +
                ");";

        // Создание таблицы логов
        final String SQL_CREATE_LOGS_TABLE = "CREATE TABLE " +
                HabitContract.LogEntry.TABLE_NAME + " (" +
                HabitContract.LogEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                HabitContract.LogEntry.COLUMN_HABIT_ID + " INTEGER NOT NULL, " +
                HabitContract.LogEntry.COLUMN_DATE + " TEXT NOT NULL, " +
                HabitContract.LogEntry.COLUMN_COMPLETED + " INTEGER NOT NULL, " +
                "FOREIGN KEY (" + HabitContract.LogEntry.COLUMN_HABIT_ID + ") REFERENCES " +
                HabitContract.HabitEntry.TABLE_NAME + "(" + HabitContract.HabitEntry._ID + ")" +
                ");";

        db.execSQL(SQL_CREATE_HABITS_TABLE);
        db.execSQL(SQL_CREATE_LOGS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + HabitContract.LogEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + HabitContract.HabitEntry.TABLE_NAME);
        onCreate(db);
    }
}
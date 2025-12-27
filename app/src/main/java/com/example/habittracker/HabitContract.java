package com.example.habittracker;

import android.provider.BaseColumns;

public class HabitContract {

    public static class HabitEntry implements BaseColumns {
        public static final String TABLE_NAME = "habits";
        public static final String COLUMN_TITLE = "title";
        public static final String COLUMN_TARGET = "target";
        public static final String COLUMN_PERIOD = "period";
        public static final String COLUMN_COLOR = "color";
        public static final String COLUMN_NOTIFICATION_TIME = "notification_time";
        public static final String COLUMN_CREATED_AT = "created_at";
    }

    public static class LogEntry implements BaseColumns {
        public static final String TABLE_NAME = "habit_logs";
        public static final String COLUMN_HABIT_ID = "habit_id";
        public static final String COLUMN_DATE = "date";
        public static final String COLUMN_COMPLETED = "completed";
    }
}
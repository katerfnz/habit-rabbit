package com.example.habittracker;

public class HabitWithProgress {
    private Habit habit;
    private int completedCount;

    public HabitWithProgress(Habit habit, int completedCount) {
        this.habit = habit;
        this.completedCount = completedCount;
    }

    public Habit getHabit() {
        return habit;
    }

    public int getCompletedCount() {
        return completedCount;
    }
}
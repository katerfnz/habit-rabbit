package com.example.habittracker;
public class Habit {
    private long id;
    private String title;
    private int target;
    private String period; // "daily", "weekly", "monthly"
    private String color;
    private String notificationTime;
    private String createdAt;

    public Habit(long id, String title, int target, String period, String color, String notificationTime, String createdAt) {
        this.id = id;
        this.title = title;
        this.target = target;
        this.period = period;
        this.color = color;
        this.notificationTime = notificationTime;
        this.createdAt = createdAt;
    }

    // Геттеры
    public long getId() { return id; }
    public String getTitle() { return title; }
    public int getTarget() { return target; }
    public String getPeriod() { return period; }
    public String getColor() { return color; }
    public String getNotificationTime() { return notificationTime; }
    public String getCreatedAt() { return createdAt; }
}
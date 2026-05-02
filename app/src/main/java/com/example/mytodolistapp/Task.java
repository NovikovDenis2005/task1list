package com.example.mytodolistapp;

public class Task {
    public int id;
    public String text;
    public boolean isCompleted;
    public boolean isImportant;
    public long createdAt;
    public long deadline;
    public long completedAt;

    public Task(int id, String text) {
        this.id = id;
        this.text = text;
        this.isCompleted = false;
        this.isImportant = false;
        this.createdAt = System.currentTimeMillis();
        this.deadline = 0;
        this.completedAt = 0;
    }

    public Task(int id, String text, long deadline) {
        this(id, text);
        this.deadline = deadline;
    }

    public boolean isOverdue() {
        return deadline > 0 && !isCompleted && System.currentTimeMillis() > (deadline + 86400000L);
    }
}
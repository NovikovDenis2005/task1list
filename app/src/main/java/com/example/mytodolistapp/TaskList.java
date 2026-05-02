package com.example.mytodolistapp;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.List;

public class TaskList {

    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    public TaskList() {
        addTask("Buy groceries");
        Task t = addTask("Call Mom");
        t.isImportant = true;
    }

    public Task addTask(String text, long deadline) {
        Task t = new Task(nextId++, text, deadline);
        tasks.add(t);
        return t;
    }

    public Task addTask(String text) {
        return addTask(text, 0);
    }

    public Task getTask(int id) {
        for (Task t : tasks) if (t.id == id) return t;
        return null;
    }

    public boolean removeTask(int id) {
        return tasks.removeIf(t -> t.id == id);
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public List<Task> getTasksForDate(long startOfDayMillis) {
        List<Task> res = new ArrayList<>();
        Calendar calTask = Calendar.getInstance();
        Calendar calTarget = Calendar.getInstance();
        calTarget.setTimeInMillis(startOfDayMillis);

        for (Task t : tasks) {
            if (t.deadline != 0) {
                calTask.setTimeInMillis(t.deadline);
                boolean sameDay = calTask.get(Calendar.YEAR) == calTarget.get(Calendar.YEAR) &&
                        calTask.get(Calendar.DAY_OF_YEAR) == calTarget.get(Calendar.DAY_OF_YEAR);
                if (sameDay) {
                    res.add(t);
                }
            }
        }
        return res;
    }

    public int getCompletedCountForDate(long dateMillis) {
        int count = 0;
        Calendar calCheck = Calendar.getInstance();
        Calendar calTarget = Calendar.getInstance();
        calTarget.setTimeInMillis(dateMillis);

        for (Task t : tasks) {
            if (t.isCompleted) {
                long effectiveDate;

                if (t.deadline > 0) {
                    effectiveDate = t.deadline;
                } else {
                    effectiveDate = t.completedAt;
                }

                if (effectiveDate > 0) {
                    calCheck.setTimeInMillis(effectiveDate);
                    boolean sameDay = calCheck.get(Calendar.YEAR) == calTarget.get(Calendar.YEAR) &&
                            calCheck.get(Calendar.DAY_OF_YEAR) == calTarget.get(Calendar.DAY_OF_YEAR);
                    if (sameDay) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public boolean setDeadline(int id, long deadlineMillis) {
        Task t = getTask(id);
        if (t != null) {
            t.deadline = deadlineMillis;
            return true;
        }
        return false;
    }

    public void clearCompleted() {
        tasks.removeIf(t -> t.isCompleted);
    }

    public int getTotalCount() {
        return tasks.size();
    }

    public int getCompletedCount() {
        int c = 0;
        for (Task t : tasks) if (t.isCompleted) c++;
        return c;
    }

    public int getPendingCount() {
        return getTotalCount() - getCompletedCount();
    }
}
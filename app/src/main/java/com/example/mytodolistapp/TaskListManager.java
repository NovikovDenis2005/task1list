package com.example.mytodolistapp;

import java.util.ArrayList;
import java.util.List;

public class TaskListManager {

    private final TaskList taskList = new TaskList();
    private final List<TaskListChangeListener> listeners = new ArrayList<>();

    public interface TaskListChangeListener {
        void onTaskListChanged();
    }

    public void addChangeListener(TaskListChangeListener l) {
        if (!listeners.contains(l)) listeners.add(l);
    }

    public void removeChangeListener(TaskListChangeListener l) {
        listeners.remove(l);
    }

    private void notifyChange() {
        for (TaskListChangeListener l : listeners) l.onTaskListChanged();
    }

    public Task addTask(String text) {
        Task t = taskList.addTask(text);
        notifyChange();
        return t;
    }

    public Task addTaskWithDate(String text, long dateMillis) {
        Task t = taskList.addTask(text, dateMillis);
        notifyChange();
        return t;
    }

    public void removeTask(int id) {
        taskList.removeTask(id);
        notifyChange();
    }

    public void setAllTasks(List<Task> newTasks) {
        if (newTasks != null) {
            this.taskList.getAllTasks().clear();
            this.taskList.getAllTasks().addAll(newTasks);
            notifyChange();
        }
    }
    public void toggleTaskCompleted(int id) {
        Task t = taskList.getTask(id);
        if (t != null) {
            t.isCompleted = !t.isCompleted;
            if (t.isCompleted) {
                t.completedAt = System.currentTimeMillis();
            } else {
                t.completedAt = 0;
            }
            notifyChange();
        }
    }

    public void toggleTaskImportant(int id) {
        Task t = taskList.getTask(id);
        if (t != null) {
            t.isImportant = !t.isImportant;
            notifyChange();
        }
    }

    public void updateTaskDate(int id, long dateMillis) {
        if (taskList.setDeadline(id, dateMillis)) {
            notifyChange();
        }
    }

    public List<Task> getAllTasks() { return taskList.getAllTasks(); }
    public List<Task> getTasksForDate(long dateMillis) { return taskList.getTasksForDate(dateMillis); }
    public int getTotalCount() { return taskList.getTotalCount(); }
    public int getCompletedCount() { return taskList.getCompletedCount(); }
    public int getCompletedCountForDate(long dateMillis) { return taskList.getCompletedCountForDate(dateMillis); }
}
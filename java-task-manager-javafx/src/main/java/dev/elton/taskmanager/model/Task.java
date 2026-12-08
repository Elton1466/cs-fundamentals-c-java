package dev.elton.taskmanager.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing a persisted task item.
 */
public class Task {
    private final int id;
    private String title;
    private boolean completed;
    private LocalDateTime updatedAt;

    public Task(String title) {
        this(0, title, false, LocalDateTime.now());
    }

    public Task(int id, String title, boolean completed, LocalDateTime updatedAt) {
        this.id = id;
        this.title = validateTitle(title);
        this.completed = completed;
        this.updatedAt = Objects.requireNonNull(updatedAt, "Updated timestamp must not be null.");
    }

    private static String validateTitle(String rawTitle) {
        if (rawTitle == null || rawTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title must not be null or blank.");
        }
        return rawTitle.trim();
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = validateTitle(title);
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Task task)) {
            return false;
        }
        return id == task.id
                && completed == task.completed
                && Objects.equals(title, task.title)
                && Objects.equals(updatedAt, task.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, completed, updatedAt);
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | Updated: %s",
                id, title, (completed ? "Completed" : "Pending"), updatedAt);
    }
}

package dev.elton.taskmanager.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    @DisplayName("Trims valid title and rejects null or blank titles")
    void validatesTaskTitle() {
        Task task = new Task("  Study SQLite indexing  ");
        assertEquals("Study SQLite indexing", task.getTitle());
        assertFalse(task.isCompleted());
        assertNotNull(task.getUpdatedAt());

        assertThrows(IllegalArgumentException.class, () -> new Task(null));
        assertThrows(IllegalArgumentException.class, () -> new Task("   "));
        assertThrows(IllegalArgumentException.class, () -> task.setTitle(""));
    }

    @Test
    @DisplayName("Supports title/status updates and value equality")
    void supportsUpdatesAndEquality() {
        LocalDateTime ts = LocalDateTime.of(2026, 9, 10, 12, 0);
        Task a = new Task(1, "Task A", false, ts);
        Task b = new Task(1, "Task A", false, ts);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        a.setTitle("Task A Updated");
        assertEquals("Task A Updated", a.getTitle());
        a.setCompleted(true);
        assertTrue(a.isCompleted());
    }
}

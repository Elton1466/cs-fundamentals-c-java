package dev.elton.taskmanager.dao;

import dev.elton.taskmanager.exception.DataAccessException;
import dev.elton.taskmanager.model.Task;
import dev.elton.taskmanager.model.TaskFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SqliteTaskDAOTest {

    @TempDir
    Path tempDir;

    private SqliteTaskDAO dao;

    @BeforeEach
    void setUp() {
        Path dbFile = tempDir.resolve("test-tasks.db");
        dao = new SqliteTaskDAO("jdbc:sqlite:" + dbFile.toAbsolutePath());
    }

    @Test
    @DisplayName("Inserts tasks returning generated IDs and filters by ALL, PENDING, COMPLETED in DESC order")
    void insertFilterAndOrderTasks() {
        Task first = dao.insert(new Task("Implement SQLite DAO"));
        Task second = dao.insert(new Task("Write JUnit 5 tests"));

        assertTrue(first.getId() > 0);
        assertTrue(second.getId() > first.getId());

        List<Task> all = dao.findByFilter(TaskFilter.ALL);
        assertEquals(2, all.size());
        assertEquals(second.getId(), all.get(0).getId());
        assertEquals(first.getId(), all.get(1).getId());

        assertEquals(2, dao.findByFilter(TaskFilter.PENDING).size());
        assertEquals(0, dao.findByFilter(TaskFilter.COMPLETED).size());

        assertTrue(dao.updateStatus(first.getId(), true));
        assertEquals(1, dao.findByFilter(TaskFilter.PENDING).size());
        assertEquals(1, dao.findByFilter(TaskFilter.COMPLETED).size());
    }

    @Test
    @DisplayName("Updates task title and returns false when targeting non-existent IDs")
    void updatesAndHandlesNonExistentIds() {
        Task inserted = dao.insert(new Task("Initial title"));
        assertTrue(dao.updateTitle(inserted.getId(), "Updated title"));

        List<Task> all = dao.findByFilter(TaskFilter.ALL);
        assertEquals("Updated title", all.get(0).getTitle());

        // Regression test: legacy DAO unconditionally returned true even when 0 rows were affected.
        assertFalse(dao.updateStatus(999_999, true));
        assertFalse(dao.updateTitle(999_999, "Ghost"));
        assertFalse(dao.delete(999_999));

        assertTrue(dao.delete(inserted.getId()));
        assertTrue(dao.findByFilter(TaskFilter.ALL).isEmpty());
    }

    @Test
    @DisplayName("Rejects blank title updates and throws DataAccessException on unreachable JDBC URL")
    void validatesErrorsExplicitly() {
        Task inserted = dao.insert(new Task("Valid task"));
        assertThrows(IllegalArgumentException.class, () -> dao.updateTitle(inserted.getId(), "   "));
        assertThrows(IllegalArgumentException.class, () -> new SqliteTaskDAO("  "));
        assertThrows(DataAccessException.class, () -> new SqliteTaskDAO("jdbc:sqlite:/nonexistent_dir_xyz/bad.db"));
    }
}

package dev.elton.taskmanager.dao;

import dev.elton.taskmanager.exception.DataAccessException;
import dev.elton.taskmanager.model.Task;
import dev.elton.taskmanager.model.TaskFilter;
import dev.elton.taskmanager.util.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * SQLite JDBC implementation of {@link TaskRepository} using constructor-injected JDBC URL,
 * parameterized PreparedStatements, generated key retrieval, and explicit error propagation.
 */
public class SqliteTaskDAO implements TaskRepository {

    private static final String CREATE_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS tasks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL CHECK(length(trim(title)) > 0),
                completed INTEGER NOT NULL CHECK(completed IN (0, 1)),
                updated_at TEXT NOT NULL
            )
            """;

    private static final String CREATE_INDEX_SQL =
            "CREATE INDEX IF NOT EXISTS idx_tasks_completed ON tasks(completed)";

    private final String jdbcUrl;

    public SqliteTaskDAO() {
        this(DatabaseConfig.getJdbcUrl());
    }

    public SqliteTaskDAO(String jdbcUrl) {
        if (jdbcUrl == null || jdbcUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("JDBC URL must not be blank.");
        }
        this.jdbcUrl = jdbcUrl.trim();
        initializeSchema();
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    private void initializeSchema() {
        try (Connection conn = openConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(CREATE_TABLE_SQL);
            stmt.execute(CREATE_INDEX_SQL);
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to initialize SQLite schema at " + jdbcUrl, ex);
        }
    }

    @Override
    public Task insert(Task task) {
        Objects.requireNonNull(task, "Task must not be null.");
        String sql = "INSERT INTO tasks(title, completed, updated_at) VALUES(?, ?, ?)";

        try (Connection conn = openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, task.getTitle());
            pstmt.setInt(2, task.isCompleted() ? 1 : 0);
            pstmt.setString(3, task.getUpdatedAt().toString());
            pstmt.executeUpdate();

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    return new Task(generatedId, task.getTitle(), task.isCompleted(), task.getUpdatedAt());
                }
            }
            throw new DataAccessException("SQLite insert succeeded but did not return a generated ID.");
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to insert task: " + task.getTitle(), ex);
        }
    }

    @Override
    public boolean updateStatus(int id, boolean completed) {
        String sql = "UPDATE tasks SET completed = ?, updated_at = ? WHERE id = ?";

        try (Connection conn = openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, completed ? 1 : 0);
            pstmt.setString(2, LocalDateTime.now().toString());
            pstmt.setInt(3, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update status for task ID " + id, ex);
        }
    }

    @Override
    public boolean updateTitle(int id, String newTitle) {
        if (newTitle == null || newTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title must not be null or blank.");
        }
        String sql = "UPDATE tasks SET title = ?, updated_at = ? WHERE id = ?";

        try (Connection conn = openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newTitle.trim());
            pstmt.setString(2, LocalDateTime.now().toString());
            pstmt.setInt(3, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update title for task ID " + id, ex);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection conn = openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete task ID " + id, ex);
        }
    }

    @Override
    public List<Task> findByFilter(TaskFilter filter) {
        TaskFilter resolved = filter == null ? TaskFilter.ALL : filter;
        boolean filterByStatus = resolved != TaskFilter.ALL;
        String sql = filterByStatus
                ? "SELECT id, title, completed, updated_at FROM tasks WHERE completed = ? ORDER BY id DESC"
                : "SELECT id, title, completed, updated_at FROM tasks ORDER BY id DESC";

        List<Task> tasks = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (filterByStatus) {
                pstmt.setInt(1, resolved == TaskFilter.COMPLETED ? 1 : 0);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    tasks.add(mapRow(rs));
                }
            }
            return tasks;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to list tasks for filter " + resolved, ex);
        }
    }

    private Task mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String title = rs.getString("title");
        boolean completed = rs.getInt("completed") == 1;
        String rawTimestamp = rs.getString("updated_at");
        try {
            LocalDateTime updatedAt = LocalDateTime.parse(rawTimestamp);
            return new Task(id, title, completed, updatedAt);
        } catch (DateTimeParseException ex) {
            throw new DataAccessException(
                    "Corrupted timestamp '" + rawTimestamp + "' on task ID " + id, ex
            );
        }
    }
}

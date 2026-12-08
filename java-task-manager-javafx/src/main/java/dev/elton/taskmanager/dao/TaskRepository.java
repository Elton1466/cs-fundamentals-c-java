package dev.elton.taskmanager.dao;

import dev.elton.taskmanager.model.Task;
import dev.elton.taskmanager.model.TaskFilter;

import java.util.List;

/**
 * Persistence contract for Task CRUD operations.
 */
public interface TaskRepository {
    Task insert(Task task);

    boolean updateStatus(int id, boolean completed);

    boolean updateTitle(int id, String newTitle);

    boolean delete(int id);

    List<Task> findByFilter(TaskFilter filter);
}

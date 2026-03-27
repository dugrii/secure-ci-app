package com.secureapp.service;

import com.secureapp.model.Task;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service layer for task management operations.
 */
@Service
public class TaskService {

    private final List<Task> tasks = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong();

    /**
     * Retrieves all tasks.
     *
     * @return list of all tasks
     */
    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    /**
     * Finds a task by its ID.
     *
     * @param id the task ID
     * @return an Optional containing the task, or empty if not found
     */
    public Optional<Task> getTaskById(final Long id) {
        return tasks.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst();
    }

    /**
     * Creates a new task.
     *
     * @param task the task to create
     * @return the created task with assigned ID
     */
    public Task createTask(final Task task) {
        task.setId(counter.incrementAndGet());
        tasks.add(task);
        return task;
    }

    /**
     * Updates an existing task.
     *
     * @param id          the ID of the task to update
     * @param updatedTask the updated task data
     * @return an Optional containing the updated task, or empty if not found
     */
    public Optional<Task> updateTask(final Long id, final Task updatedTask) {
        return getTaskById(id).map(existing -> {
            existing.setTitle(updatedTask.getTitle());
            existing.setDescription(updatedTask.getDescription());
            existing.setCompleted(updatedTask.isCompleted());
            return existing;
        });
    }

    /**
     * Deletes a task by its ID.
     *
     * @param id the ID of the task to delete
     * @return true if deleted, false if not found
     */
    public boolean deleteTask(final Long id) {
        return tasks.removeIf(t -> t.getId().equals(id));
    }

    /**
     * Returns the count of all tasks.
     *
     * @return the total number of tasks
     */
    public int getTaskCount() {
        return tasks.size();
    }
}

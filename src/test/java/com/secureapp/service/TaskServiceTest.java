package com.secureapp.service;

import com.secureapp.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for TaskService.
 */
@DisplayName("TaskService Unit Tests")
class TaskServiceTest {

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService();
    }

    @Test
    @DisplayName("Should return empty list when no tasks exist")
    void getAllTasks_WhenNoTasks_ReturnsEmptyList() {
        List<Task> tasks = taskService.getAllTasks();
        assertNotNull(tasks);
        assertTrue(tasks.isEmpty());
    }

    @Test
    @DisplayName("Should create task with assigned ID")
    void createTask_ValidTask_ReturnsTaskWithId() {
        Task task = new Task("Test Task", "Test Description");
        Task created = taskService.createTask(task);

        assertNotNull(created.getId());
        assertEquals("Test Task", created.getTitle());
        assertEquals("Test Description", created.getDescription());
        assertFalse(created.isCompleted());
    }

    @Test
    @DisplayName("Should retrieve task by ID")
    void getTaskById_ExistingId_ReturnsTask() {
        Task task = new Task("Find Me", "Description");
        Task created = taskService.createTask(task);

        Optional<Task> found = taskService.getTaskById(created.getId());

        assertTrue(found.isPresent());
        assertEquals("Find Me", found.get().getTitle());
    }

    @Test
    @DisplayName("Should return empty optional for non-existent ID")
    void getTaskById_NonExistentId_ReturnsEmpty() {
        Optional<Task> found = taskService.getTaskById(999L);
        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Should update existing task")
    void updateTask_ExistingId_UpdatesAndReturnsTask() {
        Task task = new Task("Original", "Original Desc");
        Task created = taskService.createTask(task);

        Task updatedData = new Task("Updated", "Updated Desc");
        updatedData.setCompleted(true);

        Optional<Task> updated = taskService.updateTask(created.getId(), updatedData);

        assertTrue(updated.isPresent());
        assertEquals("Updated", updated.get().getTitle());
        assertEquals("Updated Desc", updated.get().getDescription());
        assertTrue(updated.get().isCompleted());
    }

    @Test
    @DisplayName("Should return empty optional when updating non-existent task")
    void updateTask_NonExistentId_ReturnsEmpty() {
        Task updatedData = new Task("Updated", "Updated Desc");
        Optional<Task> result = taskService.updateTask(999L, updatedData);
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Should delete existing task")
    void deleteTask_ExistingId_ReturnsTrueAndRemovesTask() {
        Task task = new Task("Delete Me", "Desc");
        Task created = taskService.createTask(task);

        boolean deleted = taskService.deleteTask(created.getId());

        assertTrue(deleted);
        assertFalse(taskService.getTaskById(created.getId()).isPresent());
    }

    @Test
    @DisplayName("Should return false when deleting non-existent task")
    void deleteTask_NonExistentId_ReturnsFalse() {
        boolean result = taskService.deleteTask(999L);
        assertFalse(result);
    }

    @Test
    @DisplayName("Should return correct task count")
    void getTaskCount_WithMultipleTasks_ReturnsCorrectCount() {
        taskService.createTask(new Task("Task 1", "Desc 1"));
        taskService.createTask(new Task("Task 2", "Desc 2"));
        taskService.createTask(new Task("Task 3", "Desc 3"));

        assertEquals(3, taskService.getTaskCount());
    }

    @Test
    @DisplayName("Should return all created tasks")
    void getAllTasks_WithMultipleTasks_ReturnsAll() {
        taskService.createTask(new Task("Task A", "Desc A"));
        taskService.createTask(new Task("Task B", "Desc B"));

        List<Task> tasks = taskService.getAllTasks();

        assertEquals(2, tasks.size());
    }
}

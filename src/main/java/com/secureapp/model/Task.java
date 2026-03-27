package com.secureapp.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Represents a task entity.
 */
public class Task {

    private Long id;

    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 100, message = "Title must be between 1 and 100 characters")
    private String title;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    private boolean completed;

    /**
     * Default constructor.
     */
    public Task() {
    }

    /**
     * Constructor with title and description.
     *
     * @param title       the task title
     * @param description the task description
     */
    public Task(final String title, final String description) {
        this.title = title;
        this.description = description;
        this.completed = false;
    }

    /**
     * Gets the task ID.
     *
     * @return the task ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the task ID.
     *
     * @param id the task ID
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * Gets the task title.
     *
     * @return the task title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the task title.
     *
     * @param title the task title
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * Gets the task description.
     *
     * @return the task description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the task description.
     *
     * @param description the task description
     */
    public void setDescription(final String description) {
        this.description = description;
    }

    /**
     * Checks if the task is completed.
     *
     * @return true if completed, false otherwise
     */
    public boolean isCompleted() {
        return completed;
    }

    /**
     * Sets the completed status.
     *
     * @param completed the completed status
     */
    public void setCompleted(final boolean completed) {
        this.completed = completed;
    }
}

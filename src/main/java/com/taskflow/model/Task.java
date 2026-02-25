package com.taskflow.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a task with a title, description, priority, and status.
 * Each task is uniquely identified by a UUID.
 */
public class Task {

    private final String id;
    private String title;
    private String description;
    private Priority priority;
    private Status status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Creates a new task with the given title, description, and priority.
     * The ID is auto-generated, status defaults to TODO, and timestamps are set to now.
     *
     * @param title       the task title (must not be null or blank)
     * @param description an optional description (can be null)
     * @param priority    the task priority
     * @throws IllegalArgumentException if title is null or blank
     */
    public Task(String title, String description, Priority priority) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title must not be null or blank.");
        }
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
        this.priority = priority != null ? priority : Priority.MEDIUM;
        this.status = Status.TODO;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Returns the unique identifier of this task.
     *
     * @return the task ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the title of this task.
     *
     * @return the task title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Updates the title of this task and refreshes the updatedAt timestamp.
     *
     * @param title the new title
     */
    public void setTitle(String title) {
        this.title = title;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Returns the description of this task.
     *
     * @return the description, or null if not set
     */
    public String getDescription() {
        return description;
    }

    /**
     * Updates the description and refreshes the updatedAt timestamp.
     *
     * @param description the new description
     */
    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Returns the priority of this task.
     *
     * @return the priority level
     */
    public Priority getPriority() {
        return priority;
    }

    /**
     * Updates the priority and refreshes the updatedAt timestamp.
     *
     * @param priority the new priority
     */
    public void setPriority(Priority priority) {
        this.priority = priority;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Returns the current status of this task.
     *
     * @return the status
     */
    public Status getStatus() {
        return status;
    }

    /**
     * Updates the status and refreshes the updatedAt timestamp.
     *
     * @param status the new status
     */
    public void setStatus(Status status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Returns the creation timestamp of this task.
     *
     * @return the creation date and time
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns the last modification timestamp of this task.
     *
     * @return the last update date and time
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

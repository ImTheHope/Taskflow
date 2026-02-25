package com.taskflow.service;

/**
 * Thrown when a task cannot be found by its ID.
 */
public class TaskNotFoundException extends RuntimeException {

    /**
     * Creates a new exception for the given task ID.
     *
     * @param id the ID of the task that was not found
     */
    public TaskNotFoundException(String id) {
        super("Task not found: " + id);
    }
}

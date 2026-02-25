package com.taskflow.repository;

import com.taskflow.model.Priority;
import com.taskflow.model.Status;
import com.taskflow.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Defines the contract for task persistence operations.
 */
public interface TaskRepository {

    /**
     * Returns all stored tasks.
     *
     * @return a list of all tasks
     */
    List<Task> findAll();

    /**
     * Finds a task by its unique ID.
     *
     * @param id the task ID
     * @return an Optional containing the task, or empty if not found
     */
    Optional<Task> findById(String id);

    /**
     * Saves a task (creates or updates).
     *
     * @param task the task to save
     * @return the saved task
     */
    Task save(Task task);

    /**
     * Deletes a task by its ID.
     *
     * @param id the ID of the task to delete
     */
    void deleteById(String id);

    /**
     * Returns all tasks matching the given status.
     *
     * @param status the status to filter by
     * @return a list of matching tasks
     */
    List<Task> findByStatus(Status status);

    /**
     * Returns all tasks matching the given priority.
     *
     * @param priority the priority to filter by
     * @return a list of matching tasks
     */
    List<Task> findByPriority(Priority priority);
}

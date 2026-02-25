package com.taskflow.service;

import com.taskflow.model.Priority;
import com.taskflow.model.Status;
import com.taskflow.model.Task;
import com.taskflow.repository.TaskRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service layer containing all business logic for task management.
 * Delegates persistence to a {@link TaskRepository}.
 */
public class TaskService {

    private final TaskRepository repository;

    /**
     * Creates a new TaskService backed by the given repository.
     *
     * @param repository the task repository for persistence
     */
    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates and saves a new task.
     *
     * @param title       the task title (must not be null or blank)
     * @param description an optional description
     * @param priority    the priority level (defaults to MEDIUM if null)
     * @return the created task
     * @throws IllegalArgumentException if title is null or blank
     */
    public Task addTask(String title, String description, Priority priority) {
        Task task = new Task(title, description, priority);
        return repository.save(task);
    }

    /**
     * Returns a filtered and sorted list of tasks.
     *
     * @param filterStatus   optional status filter
     * @param filterPriority optional priority filter
     * @param sortBy         sort criteria: "priority", "status", or "date" (default)
     * @return the filtered and sorted task list
     */
    public List<Task> listTasks(Optional<Status> filterStatus, Optional<Priority> filterPriority, String sortBy) {
        List<Task> result = repository.findAll();

        if (filterStatus.isPresent()) {
            result = result.stream()
                    .filter(task -> task.getStatus() == filterStatus.get())
                    .collect(Collectors.toList());
        }

        if (filterPriority.isPresent()) {
            result = result.stream()
                    .filter(task -> task.getPriority() == filterPriority.get())
                    .collect(Collectors.toList());
        }

        Comparator<Task> comparator = getComparator(sortBy);
        result.sort(comparator);

        return result;
    }

    /**
     * Updates the status of an existing task.
     *
     * @param id        the task ID (or partial ID)
     * @param newStatus the new status
     * @return the updated task
     * @throws TaskNotFoundException if no task matches the given ID
     */
    public Task updateStatus(String id, Status newStatus) {
        Task task = resolveTask(id);
        task.setStatus(newStatus);
        return repository.save(task);
    }

    /**
     * Updates one or more fields of an existing task. Only non-null parameters are applied.
     *
     * @param id          the task ID (or partial ID)
     * @param title       new title, or null to keep current
     * @param description new description, or null to keep current
     * @param priority    new priority, or null to keep current
     * @return the updated task
     * @throws TaskNotFoundException if no task matches the given ID
     */
    public Task updateTask(String id, String title, String description, Priority priority) {
        Task task = resolveTask(id);

        if (title != null && !title.isBlank()) {
            task.setTitle(title);
        }
        if (description != null) {
            task.setDescription(description);
        }
        if (priority != null) {
            task.setPriority(priority);
        }

        return repository.save(task);
    }

    /**
     * Deletes a task by its ID.
     *
     * @param id the task ID (or partial ID)
     * @throws TaskNotFoundException if no task matches the given ID
     */
    public void deleteTask(String id) {
        Task task = resolveTask(id);
        repository.deleteById(task.getId());
    }

    /**
     * Returns statistics about the current task set.
     *
     * @return a {@link TaskStats} snapshot
     */
    public TaskStats getStats() {
        List<Task> allTasks = repository.findAll();
        Map<Status, Long> countByStatus = allTasks.stream()
                .collect(Collectors.groupingBy(Task::getStatus, Collectors.counting()));

        long total = allTasks.size();
        long todo = countByStatus.getOrDefault(Status.TODO, 0L);
        long inProgress = countByStatus.getOrDefault(Status.IN_PROGRESS, 0L);
        long done = countByStatus.getOrDefault(Status.DONE, 0L);
        double completionRate = total > 0 ? (double) done / total * 100.0 : 0.0;

        return new TaskStats(total, todo, inProgress, done, completionRate);
    }

    /**
     * Resolves a task by full or partial ID.
     * If multiple tasks match a partial ID, an {@link IllegalArgumentException} is thrown.
     *
     * @param partialId full or partial task ID
     * @return the matching task
     * @throws TaskNotFoundException    if no task matches
     * @throws IllegalArgumentException if multiple tasks match
     */
    private Task resolveTask(String partialId) {
        Optional<Task> exact = repository.findById(partialId);
        if (exact.isPresent()) {
            return exact.get();
        }

        List<Task> candidates = repository.findAll().stream()
                .filter(task -> task.getId().startsWith(partialId))
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            throw new TaskNotFoundException(partialId);
        }
        if (candidates.size() > 1) {
            String ids = candidates.stream()
                    .map(task -> task.getId().substring(0, 8) + " (" + task.getTitle() + ")")
                    .collect(Collectors.joining(", "));
            throw new IllegalArgumentException("Ambiguous ID '" + partialId + "'. Candidates: " + ids);
        }

        return candidates.get(0);
    }

    /**
     * Returns the appropriate comparator for the given sort criteria.
     */
    private Comparator<Task> getComparator(String sortBy) {
        if (sortBy == null) {
            return Comparator.comparing(Task::getCreatedAt).reversed();
        }
        return switch (sortBy.toLowerCase()) {
            case "priority" -> Comparator.comparing(Task::getPriority);
            case "status" -> Comparator.comparing(Task::getStatus);
            default -> Comparator.comparing(Task::getCreatedAt).reversed();
        };
    }

    /**
     * Immutable snapshot of task statistics.
     */
    public record TaskStats(long total, long todo, long inProgress, long done, double completionRate) {
    }
}

package com.taskflow.service;

import com.taskflow.model.Priority;
import com.taskflow.model.Status;
import com.taskflow.model.Task;
import com.taskflow.repository.JsonTaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    @TempDir
    Path tempDir;

    private TaskService service;

    @BeforeEach
    void setUp() {
        Path filePath = tempDir.resolve("test-tasks.json");
        JsonTaskRepository repository = new JsonTaskRepository(filePath);
        service = new TaskService(repository);
    }

    @Test
    void shouldAddTask() {
        Task task = service.addTask("New task", "A description", Priority.HIGH);

        assertNotNull(task.getId());
        assertEquals("New task", task.getTitle());
        assertEquals("A description", task.getDescription());
        assertEquals(Priority.HIGH, task.getPriority());
        assertEquals(Status.TODO, task.getStatus());
    }

    @Test
    void shouldRejectBlankTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addTask("", null, null));
    }

    @Test
    void shouldListAllTasks() {
        service.addTask("Task 1", null, null);
        service.addTask("Task 2", null, null);

        List<Task> tasks = service.listTasks(Optional.empty(), Optional.empty(), "date");
        assertEquals(2, tasks.size());
    }

    @Test
    void shouldFilterByStatus() {
        Task task = service.addTask("Task", null, null);
        service.updateStatus(task.getId(), Status.DONE);

        List<Task> doneTasks = service.listTasks(Optional.of(Status.DONE), Optional.empty(), "date");
        assertEquals(1, doneTasks.size());

        List<Task> todoTasks = service.listTasks(Optional.of(Status.TODO), Optional.empty(), "date");
        assertTrue(todoTasks.isEmpty());
    }

    @Test
    void shouldFilterByPriority() {
        service.addTask("Low", null, Priority.LOW);
        service.addTask("High", null, Priority.HIGH);

        List<Task> highTasks = service.listTasks(Optional.empty(), Optional.of(Priority.HIGH), "date");
        assertEquals(1, highTasks.size());
        assertEquals("High", highTasks.get(0).getTitle());
    }

    @Test
    void shouldUpdateStatus() {
        Task task = service.addTask("Task", null, null);

        Task updated = service.updateStatus(task.getId(), Status.IN_PROGRESS);
        assertEquals(Status.IN_PROGRESS, updated.getStatus());
    }

    @Test
    void shouldThrowOnUpdateNonexistentTask() {
        assertThrows(TaskNotFoundException.class,
                () -> service.updateStatus("nonexistent", Status.DONE));
    }

    @Test
    void shouldUpdateTaskFields() {
        Task task = service.addTask("Original", "Old desc", Priority.LOW);

        Task updated = service.updateTask(task.getId(), "New title", null, Priority.HIGH);

        assertEquals("New title", updated.getTitle());
        assertEquals("Old desc", updated.getDescription());
        assertEquals(Priority.HIGH, updated.getPriority());
    }

    @Test
    void shouldDeleteTask() {
        Task task = service.addTask("Delete me", null, null);

        service.deleteTask(task.getId());

        List<Task> tasks = service.listTasks(Optional.empty(), Optional.empty(), "date");
        assertTrue(tasks.isEmpty());
    }

    @Test
    void shouldThrowOnDeleteNonexistentTask() {
        assertThrows(TaskNotFoundException.class,
                () -> service.deleteTask("nonexistent"));
    }

    @Test
    void shouldResolvePartialId() {
        Task task = service.addTask("Partial ID test", null, null);
        String shortId = task.getId().substring(0, 5);

        Task updated = service.updateStatus(shortId, Status.DONE);
        assertEquals(Status.DONE, updated.getStatus());
    }

    @Test
    void shouldCalculateStats() {
        service.addTask("Task 1", null, null);
        Task task2 = service.addTask("Task 2", null, null);
        Task task3 = service.addTask("Task 3", null, null);
        service.updateStatus(task2.getId(), Status.IN_PROGRESS);
        service.updateStatus(task3.getId(), Status.DONE);

        TaskService.TaskStats stats = service.getStats();

        assertEquals(3, stats.total());
        assertEquals(1, stats.todo());
        assertEquals(1, stats.inProgress());
        assertEquals(1, stats.done());
        assertEquals(33.3, stats.completionRate(), 0.5);
    }

    @Test
    void shouldReturnEmptyStats() {
        TaskService.TaskStats stats = service.getStats();

        assertEquals(0, stats.total());
        assertEquals(0.0, stats.completionRate());
    }
}

package com.taskflow.repository;

import com.taskflow.model.Priority;
import com.taskflow.model.Status;
import com.taskflow.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JsonTaskRepositoryTest {

    @TempDir
    Path tempDir;

    private JsonTaskRepository repository;

    @BeforeEach
    void setUp() {
        Path filePath = tempDir.resolve("test-tasks.json");
        repository = new JsonTaskRepository(filePath);
    }

    @Test
    void shouldSaveAndFindAllTasks() {
        Task task1 = new Task("Task 1", null, Priority.LOW);
        Task task2 = new Task("Task 2", "Description", Priority.HIGH);

        repository.save(task1);
        repository.save(task2);

        List<Task> tasks = repository.findAll();
        assertEquals(2, tasks.size());
    }

    @Test
    void shouldFindTaskById() {
        Task task = new Task("Find me", null, null);
        repository.save(task);

        Optional<Task> found = repository.findById(task.getId());
        assertTrue(found.isPresent());
        assertEquals("Find me", found.get().getTitle());
    }

    @Test
    void shouldReturnEmptyForUnknownId() {
        Optional<Task> found = repository.findById("nonexistent");
        assertFalse(found.isPresent());
    }

    @Test
    void shouldUpdateExistingTask() {
        Task task = new Task("Original", null, Priority.LOW);
        repository.save(task);

        task.setTitle("Updated");
        repository.save(task);

        List<Task> tasks = repository.findAll();
        assertEquals(1, tasks.size());
        assertEquals("Updated", tasks.get(0).getTitle());
    }

    @Test
    void shouldDeleteTask() {
        Task task = new Task("Delete me", null, null);
        repository.save(task);

        repository.deleteById(task.getId());

        List<Task> tasks = repository.findAll();
        assertTrue(tasks.isEmpty());
    }

    @Test
    void shouldFilterByStatus() {
        Task task1 = new Task("Todo task", null, null);
        Task task2 = new Task("Done task", null, null);
        task2.setStatus(Status.DONE);

        repository.save(task1);
        repository.save(task2);

        List<Task> doneTasks = repository.findByStatus(Status.DONE);
        assertEquals(1, doneTasks.size());
        assertEquals("Done task", doneTasks.get(0).getTitle());
    }

    @Test
    void shouldFilterByPriority() {
        Task task1 = new Task("Low task", null, Priority.LOW);
        Task task2 = new Task("High task", null, Priority.HIGH);

        repository.save(task1);
        repository.save(task2);

        List<Task> highTasks = repository.findByPriority(Priority.HIGH);
        assertEquals(1, highTasks.size());
        assertEquals("High task", highTasks.get(0).getTitle());
    }

    @Test
    void shouldPersistAcrossInstances() {
        Path filePath = tempDir.resolve("persist-test.json");
        JsonTaskRepository repo1 = new JsonTaskRepository(filePath);

        Task task = new Task("Persistent", null, Priority.HIGH);
        repo1.save(task);

        JsonTaskRepository repo2 = new JsonTaskRepository(filePath);
        List<Task> tasks = repo2.findAll();

        assertEquals(1, tasks.size());
        assertEquals("Persistent", tasks.get(0).getTitle());
        assertEquals(Priority.HIGH, tasks.get(0).getPriority());
    }
}

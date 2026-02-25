package com.taskflow.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    void shouldCreateTaskWithDefaults() {
        Task task = new Task("Buy groceries", null, null);

        assertNotNull(task.getId());
        assertEquals("Buy groceries", task.getTitle());
        assertNull(task.getDescription());
        assertEquals(Priority.MEDIUM, task.getPriority());
        assertEquals(Status.TODO, task.getStatus());
        assertNotNull(task.getCreatedAt());
        assertNotNull(task.getUpdatedAt());
    }

    @Test
    void shouldCreateTaskWithAllFields() {
        Task task = new Task("Deploy app", "Push to production", Priority.HIGH);

        assertEquals("Deploy app", task.getTitle());
        assertEquals("Push to production", task.getDescription());
        assertEquals(Priority.HIGH, task.getPriority());
    }

    @Test
    void shouldRejectNullTitle() {
        assertThrows(IllegalArgumentException.class, () -> new Task(null, null, null));
    }

    @Test
    void shouldRejectBlankTitle() {
        assertThrows(IllegalArgumentException.class, () -> new Task("   ", null, null));
    }

    @Test
    void shouldUpdateFieldsAndRefreshTimestamp() throws InterruptedException {
        Task task = new Task("Original", null, Priority.LOW);
        java.time.LocalDateTime initialUpdate = task.getUpdatedAt();

        Thread.sleep(10);
        task.setTitle("Modified");

        assertEquals("Modified", task.getTitle());
        assertTrue(task.getUpdatedAt().isAfter(initialUpdate));
    }

    @Test
    void shouldGenerateUniqueIds() {
        Task task1 = new Task("Task 1", null, null);
        Task task2 = new Task("Task 2", null, null);

        assertNotEquals(task1.getId(), task2.getId());
    }
}

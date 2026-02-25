package com.taskflow.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.taskflow.model.Priority;
import com.taskflow.model.Status;
import com.taskflow.model.Task;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * JSON file-based implementation of {@link TaskRepository}.
 * Persists tasks to a local JSON file using Gson.
 */
public class JsonTaskRepository implements TaskRepository {

    private static final Type TASK_LIST_TYPE = new TypeToken<List<Task>>() {}.getType();

    private final Path filePath;
    private final Gson gson;
    private List<Task> tasks;

    /**
     * Creates a repository that persists tasks to the given file path.
     * If the file or parent directories do not exist, they are created automatically.
     *
     * @param filePath the path to the JSON file
     */
    public JsonTaskRepository(Path filePath) {
        this.filePath = filePath;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();
        this.tasks = load();
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(tasks);
    }

    @Override
    public Optional<Task> findById(String id) {
        return tasks.stream()
                .filter(task -> task.getId().equals(id))
                .findFirst();
    }

    @Override
    public Task save(Task task) {
        Optional<Task> existing = findById(task.getId());
        if (existing.isPresent()) {
            tasks.remove(existing.get());
        }
        tasks.add(task);
        persist();
        return task;
    }

    @Override
    public void deleteById(String id) {
        tasks.removeIf(task -> task.getId().equals(id));
        persist();
    }

    @Override
    public List<Task> findByStatus(Status status) {
        return tasks.stream()
                .filter(task -> task.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findByPriority(Priority priority) {
        return tasks.stream()
                .filter(task -> task.getPriority() == priority)
                .collect(Collectors.toList());
    }

    /**
     * Loads tasks from the JSON file. Returns an empty list if the file does not exist,
     * is empty, or contains invalid JSON.
     *
     * @return a list of tasks (never null)
     */
    private List<Task> load() {
        try {
            if (!Files.exists(filePath)) {
                return new ArrayList<>();
            }
            String json = Files.readString(filePath);
            if (json.isBlank()) {
                return new ArrayList<>();
            }
            List<Task> loaded = gson.fromJson(json, TASK_LIST_TYPE);
            return loaded != null ? loaded : new ArrayList<>();
        } catch (com.google.gson.JsonSyntaxException exception) {
            System.err.println("Warning: JSON file " + filePath + " is corrupted. Starting fresh.");
            return new ArrayList<>();
        } catch (IOException exception) {
            System.err.println("Warning: Could not load tasks from " + filePath + ". Starting fresh.");
            return new ArrayList<>();
        }
    }

    /**
     * Writes the current task list to the JSON file.
     * Creates parent directories if necessary.
     */
    private void persist() {
        try {
            Path parent = filePath.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            Files.writeString(filePath, gson.toJson(tasks, TASK_LIST_TYPE));
        } catch (IOException exception) {
            System.err.println("Error: Could not save tasks to " + filePath + ": " + exception.getMessage());
        }
    }

    /**
     * Gson TypeAdapter for {@link LocalDateTime} serialization and deserialization.
     */
    private static class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {

        private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        @Override
        public void write(JsonWriter out, LocalDateTime value) throws IOException {
            if (value == null) {
                out.nullValue();
            } else {
                out.value(value.format(FORMATTER));
            }
        }

        @Override
        public LocalDateTime read(JsonReader in) throws IOException {
            String value = in.nextString();
            return LocalDateTime.parse(value, FORMATTER);
        }
    }
}

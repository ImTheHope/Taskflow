package com.taskflow.cli;

import com.taskflow.i18n.Messages;
import com.taskflow.model.Priority;
import com.taskflow.model.Status;
import com.taskflow.model.Task;
import com.taskflow.service.TaskNotFoundException;
import com.taskflow.service.TaskService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;

/**
 * Parses user input and delegates to {@link TaskService}.
 * All output is routed through {@link ConsoleRenderer}.
 */
public class CommandParser {

    private static final Set<String> PRIORITY_KEYWORDS = Set.of(
            "low", "l", "medium", "med", "m", "high", "h"
    );

    private final TaskService service;
    private final ConsoleRenderer renderer;
    private final Messages messages;
    private final Scanner scanner;

    /**
     * Creates a new command parser.
     *
     * @param service  the task service
     * @param renderer the console renderer
     * @param messages the i18n messages
     * @param scanner  the input scanner
     */
    public CommandParser(TaskService service, ConsoleRenderer renderer, Messages messages, Scanner scanner) {
        this.service = service;
        this.renderer = renderer;
        this.messages = messages;
        this.scanner = scanner;
    }

    /**
     * Parses and executes a single command line.
     *
     * @param input the raw user input
     * @return false if the application should exit, true otherwise
     */
    public boolean execute(String input) {
        if (input == null || input.isBlank()) {
            return true;
        }

        String[] tokens = tokenize(input.trim());
        String command = tokens[0].toLowerCase();

        try {
            return switch (command) {
                case "add" -> handleAdd(tokens);
                case "list", "ls" -> handleList(tokens);
                case "done" -> handleDone(tokens);
                case "progress" -> handleProgress(tokens);
                case "edit" -> handleEdit(tokens);
                case "delete", "rm" -> handleDelete(tokens);
                case "stats" -> handleStats();
                case "help" -> handleHelp();
                case "exit", "quit" -> false;
                default -> {
                    renderer.printError(messages.errorUnknownCommand(command));
                    yield true;
                }
            };
        } catch (TaskNotFoundException exception) {
            renderer.printError(exception.getMessage());
        } catch (IllegalArgumentException exception) {
            renderer.printError(exception.getMessage());
        }
        return true;
    }

    /**
     * Handles the 'add' command: add <title> [-d description] [-p low|medium|high]
     * Also supports trailing priority without -p flag: add <title> low
     *
     * @param tokens the command tokens
     * @return true to continue execution
     */
    private boolean handleAdd(String[] tokens) {
        if (tokens.length < 2) {
            renderer.printError(messages.errorUsageAdd());
            return true;
        }

        String description = null;
        Priority priority = null;

        StringBuilder titleBuilder = new StringBuilder();
        int i = 1;

        // Check if -d or -p flags are used to determine parsing mode
        boolean hasFlags = false;
        for (String token : tokens) {
            if (token.startsWith("-")) {
                hasFlags = true;
                break;
            }
        }

        if (hasFlags) {
            // Flag mode: collect title until first flag, then parse flags
            while (i < tokens.length && !tokens[i].startsWith("-")) {
                titleBuilder.append(tokens[i]).append(" ");
                i++;
            }

            while (i < tokens.length) {
                if ("-d".equals(tokens[i]) && i + 1 < tokens.length) {
                    i++;
                    StringBuilder descBuilder = new StringBuilder();
                    while (i < tokens.length && !tokens[i].startsWith("-")) {
                        descBuilder.append(tokens[i]).append(" ");
                        i++;
                    }
                    description = descBuilder.toString().trim();
                } else if ("-p".equals(tokens[i]) && i + 1 < tokens.length) {
                    i++;
                    priority = parsePriority(tokens[i]);
                    i++;
                } else {
                    i++; // Skip unknown flags
                }
            }
        } else {
            // S擡mode: check if last word is a priority keyword
            String lastToken = tokens[tokens.length - 1].toLowerCase();
            int titleEnd = tokens.length;

            if (PRIORITY_KEYWORDS.contains(lastToken) && tokens.length > 2) {
                priority = parsePriority(lastToken);
                titleEnd = tokens.length - 1;
            }

            for (int j = 1; j < titleEnd; j++) {
                titleBuilder.append(tokens[j]).append(" ");
            }
        }

        String title = titleBuilder.toString().trim();
        if (title.isEmpty()) {
            renderer.printError(messages.errorUsageAdd());
            return true;
        }

        Task task = service.addTask(title, description, priority);
        renderer.printTaskAction(task, messages.actionCreated());
        return true;
    }

    /**
     * Handles the 'list' command: list [-s status] [-p priority] [--sort field]
     *
     * @param tokens the command tokens
     * @return true to continue execution
     */
    private boolean handleList(String[] tokens) {
        Optional<Status> filterStatus = Optional.empty();
        Optional<Priority> filterPriority = Optional.empty();
        String sortBy = "date";

        int i = 1;
        while (i < tokens.length) {
            if ("-s".equals(tokens[i]) && i + 1 < tokens.length) {
                i++;
                filterStatus = Optional.of(parseStatus(tokens[i]));
                i++;
            } else if ("-p".equals(tokens[i]) && i + 1 < tokens.length) {
                i++;
                filterPriority = Optional.of(parsePriority(tokens[i]));
                i++;
            } else if ("--sort".equals(tokens[i]) && i + 1 < tokens.length) {
                i++;
                sortBy = tokens[i];
                i++;
            } else {
                i++;
            }
        }

        List<Task> tasks = service.listTasks(filterStatus, filterPriority, sortBy);
        renderer.printTaskList(tasks);
        return true;
    }

    /**
     * Handles the 'done' command: done <id>
     *
     * @param tokens the command tokens
     * @return true to continue execution
     */
    private boolean handleDone(String[] tokens) {
        if (tokens.length < 2) {
            renderer.printError(messages.errorUsageDone());
            return true;
        }
        Task task = service.updateStatus(tokens[1], Status.DONE);
        renderer.printTaskAction(task, messages.actionMarkedDone());
        return true;
    }

    /**
     * Handles the 'progress' command: progress <id>
     *
     * @param tokens the command tokens
     * @return true to continue execution
     */
    private boolean handleProgress(String[] tokens) {
        if (tokens.length < 2) {
            renderer.printError(messages.errorUsageProgress());
            return true;
        }
        Task task = service.updateStatus(tokens[1], Status.IN_PROGRESS);
        renderer.printTaskAction(task, messages.actionMarkedInProgress());
        return true;
    }

    /**
     * Handles the 'edit' command: edit <id> [-t title] [-d desc] [-p priority]
     *
     * @param tokens the command tokens
     * @return true to continue execution
     */
    private boolean handleEdit(String[] tokens) {
        if (tokens.length < 3) {
            renderer.printError(messages.errorUsageEdit());
            return true;
        }

        String id = tokens[1];
        String title = null;
        String description = null;
        Priority priority = null;

        int i = 2;
        while (i < tokens.length) {
            if ("-t".equals(tokens[i]) && i + 1 < tokens.length) {
                i++;
                StringBuilder titleBuilder = new StringBuilder();
                while (i < tokens.length && !tokens[i].startsWith("-")) {
                    titleBuilder.append(tokens[i]).append(" ");
                    i++;
                }
                title = titleBuilder.toString().trim();
            } else if ("-d".equals(tokens[i]) && i + 1 < tokens.length) {
                i++;
                StringBuilder descBuilder = new StringBuilder();
                while (i < tokens.length && !tokens[i].startsWith("-")) {
                    descBuilder.append(tokens[i]).append(" ");
                    i++;
                }
                description = descBuilder.toString().trim();
            } else if ("-p".equals(tokens[i]) && i + 1 < tokens.length) {
                i++;
                priority = parsePriority(tokens[i]);
                i++;
            } else {
                i++;
            }
        }

        Task task = service.updateTask(id, title, description, priority);
        renderer.printTaskAction(task, messages.actionUpdated());
        return true;
    }

    /**
     * Handles the 'delete' command with confirmation: delete <id>
     *
     * @param tokens the command tokens
     * @return true to continue execution
     */
    private boolean handleDelete(String[] tokens) {
        if (tokens.length < 2) {
            renderer.printError(messages.errorUsageDelete());
            return true;
        }

        System.out.print("  " + messages.confirmDelete());
        String confirmation = scanner.nextLine().trim().toLowerCase();
        if ("y".equals(confirmation) || "yes".equals(confirmation)
                || "o".equals(confirmation) || "oui".equals(confirmation)) {
            service.deleteTask(tokens[1]);
            renderer.printSuccess(messages.actionDeleted());
        } else {
            renderer.printSuccess(messages.actionCancelled());
        }
        return true;
    }

    /**
     * Handles the 'stats' command.
     *
     * @return true to continue execution
     */
    private boolean handleStats() {
        TaskService.TaskStats stats = service.getStats();
        renderer.printStats(stats);
        return true;
    }

    /**
     * Handles the 'help' command.
     *
     * @return true to continue execution
     */
    private boolean handleHelp() {
        renderer.printHelp();
        return true;
    }

    /**
     * Parses a string into a {@link Priority} value.
     *
     * @param value the string to parse
     * @return the priority level
     * @throws IllegalArgumentException if the priority name is invalid
     */
    private Priority parsePriority(String value) {
        return switch (value.toLowerCase()) {
            case "low", "l" -> Priority.LOW;
            case "medium", "med", "m" -> Priority.MEDIUM;
            case "high", "h" -> Priority.HIGH;
            default -> throw new IllegalArgumentException(messages.errorInvalidPriority(value));
        };
    }

    /**
     * Parses a string into a {@link Status} value.
     *
     * @param value the string to parse
     * @return the status
     * @throws IllegalArgumentException if the status name is invalid
     */
    private Status parseStatus(String value) {
        return switch (value.toLowerCase()) {
            case "todo" -> Status.TODO;
            case "inprogress", "in_progress", "progress" -> Status.IN_PROGRESS;
            case "done" -> Status.DONE;
            default -> throw new IllegalArgumentException(messages.errorInvalidStatus(value));
        };
    }

    /**
     * Splits input into tokens, respecting quoted strings.
     *
     * @param input the raw input string
     * @return an array of tokens
     */
    private String[] tokenize(String input) {
        List<String> tokens = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (char ch : input.toCharArray()) {
            if (ch == '"') {
                inQuotes = !inQuotes;
            } else if (ch == ' ' && !inQuotes) {
                if (!current.isEmpty()) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(ch);
            }
        }
        if (!current.isEmpty()) {
            tokens.add(current.toString());
        }

        return tokens.toArray(String[]::new);
    }
}

package com.taskflow.cli;

import com.taskflow.i18n.Messages;
import com.taskflow.model.Priority;
import com.taskflow.model.Status;
import com.taskflow.model.Task;
import com.taskflow.service.TaskService;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Handles all terminal output formatting, including colors, tables, and banners.
 * This is the only class that should use System.out directly.
 */
public class ConsoleRenderer {

    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String CYAN = "\u001B[36m";
    private static final String BOLD = "\u001B[1m";
    private static final String DIM = "\u001B[2m";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Messages messages;

    /**
     * Creates a new renderer with the given message translations.
     *
     * @param messages the i18n messages
     */
    public ConsoleRenderer(Messages messages) {
        this.messages = messages;
    }

    /**
     * Prints the application banner at startup.
     */
    public void printBanner() {
        System.out.println(CYAN + BOLD);
        System.out.println("  +======================================+");
        System.out.println("  |         # TaskFlow CLI #              |");
        System.out.println("  |    " + messages.bannerTagline() + padRight("", 34 - messages.bannerTagline().length()) + "|");
        System.out.println("  +======================================+");
        System.out.println(RESET);
        System.out.println(DIM + "  Type 'help' to see available commands." + RESET);
        System.out.println();
    }

    /**
     * Prints a formatted table of tasks.
     *
     * @param tasks the tasks to display
     */
    public void printTaskList(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println(DIM + "  " + messages.noTasksFound() + RESET);
            return;
        }

        String header = String.format("  %-8s %-30s %-16s %-10s %-16s",
                messages.headerID(), messages.headerTitle(), messages.headerStatus(),
                messages.headerPriority(), messages.headerCreated());
        System.out.println(BOLD + header + RESET);
        System.out.println("  " + "-".repeat(84));

        for (Task task : tasks) {
            String shortId = task.getId().substring(0, 8);
            String title = truncate(task.getTitle(), 28);
            String status = getStatusLabel(task.getStatus());
            String priority = task.getPriority().getColorCode() + getPriorityLabel(task.getPriority()) + RESET;
            String created = task.getCreatedAt().format(DATE_FMT);

            System.out.printf("  %-8s %-30s %-16s %-18s %-16s%n",
                    shortId, title, status, priority, created);
        }
        System.out.println();
    }

    /**
     * Prints details of a single task after creation or update.
     *
     * @param task    the task to display
     * @param action  the action performed
     */
    public void printTaskAction(Task task, String action) {
        System.out.println(GREEN + "  > " + action + ": " + RESET + BOLD + task.getTitle() + RESET
                + DIM + " [" + task.getId().substring(0, 8) + "]" + RESET);
    }

    /**
     * Prints task statistics with a progress bar.
     *
     * @param stats the statistics snapshot
     */
    public void printStats(TaskService.TaskStats stats) {
        System.out.println(BOLD + "  " + messages.statsTitle() + RESET);
        System.out.println("  " + "-".repeat(30));
        System.out.printf("  %-16s %d%n", messages.statsTotal() + ":", stats.total());
        System.out.printf("  %-16s %d%n", messages.statsTodo() + ":", stats.todo());
        System.out.printf("  %-16s %d%n", messages.statsInProgress() + ":", stats.inProgress());
        System.out.printf("  %-16s %d%n", messages.statsDone() + ":", stats.done());
        System.out.println();

        int barWidth = 20;
        int filled = (int) Math.round(stats.completionRate() / 100.0 * barWidth);
        String bar = "#".repeat(filled) + "-".repeat(barWidth - filled);
        System.out.printf("  %s: %s%s%s %.1f%%%n", messages.statsCompletion(), GREEN, bar, RESET, stats.completionRate());
        System.out.println();
    }

    /**
     * Prints a success message in green.
     *
     * @param message the message to display
     */
    public void printSuccess(String message) {
        System.out.println(GREEN + "  > " + message + RESET);
    }

    /**
     * Prints an error message in red.
     *
     * @param message the error message
     */
    public void printError(String message) {
        System.out.println(RED + "  x " + message + RESET);
    }

    /**
     * Prints the help text listing all available commands.
     */
    public void printHelp() {
        System.out.println(BOLD + "  " + messages.helpTitle() + RESET);
        System.out.println("  " + "-".repeat(50));
        System.out.println("  add <title> [-d desc] [-p low|medium|high]");
        System.out.println("      " + messages.helpAdd());
        System.out.println();
        System.out.println("  list [-s todo|inprogress|done] [-p low|medium|high] [--sort date|priority|status]");
        System.out.println("      " + messages.helpList());
        System.out.println();
        System.out.println("  done <id>          " + messages.helpDone());
        System.out.println("  progress <id>      " + messages.helpProgress());
        System.out.println("  edit <id> [-t title] [-d desc] [-p low|medium|high]");
        System.out.println("      " + messages.helpEdit());
        System.out.println();
        System.out.println("  delete <id>        " + messages.helpDelete());
        System.out.println("  stats              " + messages.helpStats());
        System.out.println("  help               " + messages.helpHelp());
        System.out.println("  exit               " + messages.helpExit());
        System.out.println();
        System.out.println(DIM + "  " + messages.tipShortIds() + RESET);
        System.out.println();
    }

    /**
     * Prints the input prompt.
     */
    public void printPrompt() {
        System.out.print(CYAN + "  taskflow> " + RESET);
    }

    /**
     * Returns the localized label for a status.
     *
     * @param status the status to label
     * @return the localized string
     */
    private String getStatusLabel(Status status) {
        return switch (status) {
            case TODO -> messages.statusTodo();
            case IN_PROGRESS -> messages.statusInProgress();
            case DONE -> messages.statusDone();
        };
    }

    /**
     * Returns the localized label for a priority.
     *
     * @param priority the priority to label
     * @return the localized string
     */
    private String getPriorityLabel(Priority priority) {
        return switch (priority) {
            case LOW -> messages.priorityLow();
            case MEDIUM -> messages.priorityMedium();
            case HIGH -> messages.priorityHigh();
        };
    }

    /**
     * Truncates a string to the given max length, appending "..." if needed.
     *
     * @param text      the text to truncate
     * @param maxLength the maximum allowed length (including dots)
     * @return the truncated string
     */
    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    /**
     * Pads a string with spaces on the right.
     *
     * @param text   the text to pad (currently unused, but follows common utility pattern)
     * @param length the number of spaces to return
     * @return a string consisting of 'length' spaces
     */
    private String padRight(String text, int length) {
        if (length <= 0) {
            return "";
        }
        return " ".repeat(length);
    }
}

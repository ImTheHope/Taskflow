package com.taskflow.i18n;

/**
 * English translations for all user-facing messages.
 */
public class MessagesEN implements Messages {

    @Override public String bannerTagline() { return "Your tasks, under control."; }

    @Override public String statusTodo() { return "[TODO]"; }
    @Override public String statusInProgress() { return "[IN PROGRESS]"; }
    @Override public String statusDone() { return "[DONE]"; }

    @Override public String priorityLow() { return "Low"; }
    @Override public String priorityMedium() { return "Medium"; }
    @Override public String priorityHigh() { return "High"; }

    @Override public String actionCreated() { return "Created"; }
    @Override public String actionUpdated() { return "Updated"; }
    @Override public String actionMarkedDone() { return "Marked as done"; }
    @Override public String actionMarkedInProgress() { return "Marked as in progress"; }
    @Override public String actionDeleted() { return "Task deleted."; }
    @Override public String actionCancelled() { return "Deletion cancelled."; }

    @Override public String confirmDelete() { return "Are you sure? (y/n): "; }
    @Override public String chooseLanguage() { return "Choose language / Choisir la langue (en/fr): "; }

    @Override public String errorUnknownCommand(String cmd) { return "Unknown command: " + cmd + ". Type 'help' for available commands."; }
    @Override public String errorUsageAdd() { return "Usage: add <title> [-d description] [-p low|medium|high]"; }
    @Override public String errorUsageDone() { return "Usage: done <id>"; }
    @Override public String errorUsageProgress() { return "Usage: progress <id>"; }
    @Override public String errorUsageEdit() { return "Usage: edit <id> [-t title] [-d description] [-p low|medium|high]"; }
    @Override public String errorUsageDelete() { return "Usage: delete <id>"; }
    @Override public String errorInvalidPriority(String v) { return "Invalid priority: " + v + ". Use: low, medium, high"; }
    @Override public String errorInvalidStatus(String v) { return "Invalid status: " + v + ". Use: todo, inprogress, done"; }

    @Override public String noTasksFound() { return "No tasks found."; }
    @Override public String headerID() { return "ID"; }
    @Override public String headerTitle() { return "TITLE"; }
    @Override public String headerStatus() { return "STATUS"; }
    @Override public String headerPriority() { return "PRIORITY"; }
    @Override public String headerCreated() { return "CREATED"; }
    @Override public String tipShortIds() { return "Tip: You can use short IDs (first 4-5 characters)."; }

    @Override public String statsTitle() { return "Task Statistics"; }
    @Override public String statsTotal() { return "Total"; }
    @Override public String statsTodo() { return "To Do"; }
    @Override public String statsInProgress() { return "In Progress"; }
    @Override public String statsDone() { return "Done"; }
    @Override public String statsCompletion() { return "Completion"; }

    @Override public String helpTitle() { return "Available Commands:"; }
    @Override public String helpAdd() { return "Add a new task"; }
    @Override public String helpList() { return "List tasks with optional filters"; }
    @Override public String helpDone() { return "Mark a task as done"; }
    @Override public String helpProgress() { return "Mark a task as in progress"; }
    @Override public String helpEdit() { return "Edit a task"; }
    @Override public String helpDelete() { return "Delete a task"; }
    @Override public String helpStats() { return "Show statistics"; }
    @Override public String helpHelp() { return "Show this help"; }
    @Override public String helpExit() { return "Quit TaskFlow"; }

    @Override public String goodbye() { return "Goodbye!"; }
}

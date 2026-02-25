package com.taskflow.i18n;

/**
 * Defines all user-facing messages for internationalization.
 */
public interface Messages {

    // === Banner ===
    String bannerTagline();

    // === Status labels ===
    String statusTodo();
    String statusInProgress();
    String statusDone();

    // === Priority labels ===
    String priorityLow();
    String priorityMedium();
    String priorityHigh();

    // === Actions ===
    String actionCreated();
    String actionUpdated();
    String actionMarkedDone();
    String actionMarkedInProgress();
    String actionDeleted();
    String actionCancelled();

    // === Prompts ===
    String confirmDelete();
    String chooseLanguage();

    // === Errors ===
    String errorUnknownCommand(String command);
    String errorUsageAdd();
    String errorUsageDone();
    String errorUsageProgress();
    String errorUsageEdit();
    String errorUsageDelete();
    String errorInvalidPriority(String value);
    String errorInvalidStatus(String value);

    // === List ===
    String noTasksFound();
    String headerID();
    String headerTitle();
    String headerStatus();
    String headerPriority();
    String headerCreated();
    String tipShortIds();

    // === Stats ===
    String statsTitle();
    String statsTotal();
    String statsTodo();
    String statsInProgress();
    String statsDone();
    String statsCompletion();

    // === Help ===
    String helpTitle();
    String helpAdd();
    String helpList();
    String helpDone();
    String helpProgress();
    String helpEdit();
    String helpDelete();
    String helpStats();
    String helpHelp();
    String helpExit();

    // === Misc ===
    String goodbye();
}

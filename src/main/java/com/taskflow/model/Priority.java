package com.taskflow.model;

/**
 * Represents the priority level of a task.
 * Each priority has an ANSI color code for terminal rendering.
 */
public enum Priority {

    LOW("\u001B[32m"),
    MEDIUM("\u001B[33m"),
    HIGH("\u001B[31m");

    private final String colorCode;

    Priority(String colorCode) {
        this.colorCode = colorCode;
    }

    /**
     * Returns the ANSI color code for terminal display.
     *
     * @return the ANSI escape code
     */
    public String getColorCode() {
        return colorCode;
    }
}

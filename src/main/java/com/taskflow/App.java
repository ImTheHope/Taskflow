package com.taskflow;

import com.taskflow.cli.CommandParser;
import com.taskflow.cli.ConsoleRenderer;
import com.taskflow.i18n.Messages;
import com.taskflow.i18n.MessagesEN;
import com.taskflow.i18n.MessagesFR;
import com.taskflow.repository.JsonTaskRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.service.TaskService;

import java.nio.file.Path;
import java.util.Scanner;

/**
 * Main entry point for the TaskFlow CLI application.
 * Wires up all dependencies and runs the command loop.
 */
public class App {

    private static final String DATA_FILE = "data/tasks.json";

    /**
     * Application entry point.
     *
     * @param args command-line arguments. Use --lang=fr or --lang=en to skip the prompt.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Messages messages = selectLanguage(args, scanner);

        TaskRepository repository = new JsonTaskRepository(Path.of(DATA_FILE));
        TaskService service = new TaskService(repository);
        ConsoleRenderer renderer = new ConsoleRenderer(messages);
        CommandParser parser = new CommandParser(service, renderer, messages, scanner);

        renderer.printBanner();

        boolean running = true;
        while (running) {
            renderer.printPrompt();
            String input = scanner.nextLine();
            running = parser.execute(input);
        }

        System.out.println("  " + messages.goodbye());
        scanner.close();
    }

    /**
     * Selects the language from args or by prompting the user.
     */
    private static Messages selectLanguage(String[] args, Scanner scanner) {
        // Check command-line args first
        for (String arg : args) {
            if ("--lang=fr".equalsIgnoreCase(arg)) {
                return new MessagesFR();
            }
            if ("--lang=en".equalsIgnoreCase(arg)) {
                return new MessagesEN();
            }
        }

        // Prompt user
        System.out.print("  Choose language / Choisir la langue (en/fr): ");
        String choice = scanner.nextLine().trim().toLowerCase();

        if ("fr".equals(choice) || "français".equals(choice) || "francais".equals(choice)) {
            return new MessagesFR();
        }
        return new MessagesEN();
    }
}

package com.grzegorzpanasiuk;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class TaskConsole implements CommandLineRunner {

    private static final int DESCRIPTION_COLUMN_WIDTH = Task.MAX_DESCRIPTION_LENGTH;
    private static final String TASK_ROW_FORMAT =
            "Task: %03d"
                    + " | Description: %-" + DESCRIPTION_COLUMN_WIDTH + "." + DESCRIPTION_COLUMN_WIDTH + "s"
                    + " | Status: %-3.3s";

    private final TaskRepository taskRepository;
    private final InputStream input;
    private final PrintStream output;

    public TaskConsole(TaskRepository taskRepository, InputStream input, PrintStream output) {
        this.taskRepository = taskRepository;
        this.input = input;
        this.output = output;
    }

    @Override
    public void run(String... args) {
        Scanner scanner = new Scanner(input);
        Command command;

        do {
            output.println("Enter the command (type HELP for a list of allowed commands)");
            command = readTrimmedLine(scanner).map(Command::fromText).orElse(Command.EXIT);
            switch (command) {
                case ADD:
                    displayMessage("Description (" + Task.MIN_DESCRIPTION_LENGTH
                            + "-" + Task.MAX_DESCRIPTION_LENGTH + " characters): ", false);
                    Optional<String> description = readTrimmedLine(scanner);
                    if (description.isEmpty()) {
                        command = Command.EXIT;
                        break;
                    }
                    addTaskAndReport(description.orElseThrow(), taskRepository);
                    break;
                case DELETE:
                    displayMessage("Delete task with number: ", false);
                    Optional<String> taskToDelete = readTrimmedLine(scanner);
                    if (taskToDelete.isEmpty()) {
                        command = Command.EXIT;
                        break;
                    }
                    int taskNumberToBeDeleted;
                    try {
                        taskNumberToBeDeleted = Integer.parseInt(taskToDelete.orElseThrow());
                    } catch (NumberFormatException e) {
                        displayMessage("You didn't enter a number!", true);
                        break;
                    }
                    boolean deleted = taskRepository.deleteById(taskNumberToBeDeleted);
                    if (deleted) {
                        displayMessage("Task with number " + taskNumberToBeDeleted + " was deleted.", true);
                    } else {
                        displayMessage("Task with number " + taskNumberToBeDeleted + " does not exist!", true);
                    }
                    break;
                case HELP:
                    displayMessage("Commands: " + Command.allowedCommands(), true);
                    break;
                case LIST:
                    List<Task> allTasks = taskRepository.findAll();
                    if (allTasks.isEmpty()) {
                        displayMessage("Task list is empty.", true);
                        break;
                    }
                    printAllTasks(allTasks);
                    break;
                case MARK:
                    displayMessage("Mark given task as done, enter task number: ", false);
                    Optional<String> taskToMarkAsDone = readTrimmedLine(scanner);
                    if (taskToMarkAsDone.isEmpty()) {
                        command = Command.EXIT;
                        break;
                    }
                    int taskNumberToBeMarked;
                    try {
                        taskNumberToBeMarked = Integer.parseInt(taskToMarkAsDone.orElseThrow());
                    } catch (NumberFormatException e) {
                        displayMessage("You didn't enter a number!", true);
                        break;
                    }

                    Optional<Task> found = taskRepository.findById(taskNumberToBeMarked);
                    found.ifPresentOrElse(
                            task -> {
                                boolean marked = task.markAsDone();
                                if (marked) {
                                    displayMessage("Task with number " + task.getId() + " was marked as done.", true);
                                } else {
                                    displayMessage("Task with number " + task.getId() + " was already marked as done!", true);
                                }
                            },
                            () -> displayMessage("Task with number " + taskNumberToBeMarked + " does not exist!", true)
                    );
                    break;
                case UNKNOWN:
                    displayMessage("Invalid command, allowed commands are: " + Command.allowedCommands(), true);
                    break;
            }
        } while (command != Command.EXIT);
        scanner.close();
        displayMessage("Goodbye!", true);
    }

    /**
     * Reads the next line and removes surrounding whitespace.
     *
     * @return the trimmed line (an empty string for an empty line),
     *         or an empty {@code Optional} when the input has ended,
     *         e.g. the user pressed Ctrl+D or piped input ran out
     */
    static Optional<String> readTrimmedLine(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            return Optional.empty();
        }
        return Optional.of(scanner.nextLine().trim());
    }

    private void displayMessage(String message, boolean addNewLine) {
        if (addNewLine) message += "\n";
        output.print(message);
    }

    private void addTaskAndReport(String description, TaskRepository taskRepository) {
        List<String> errors = addTask(description, taskRepository);
        if (!errors.isEmpty()) {
            for (String error : errors) {
                displayMessage(error, true);
            }
            return;
        }
        displayMessage("New task added.", true);
        printAllTasks(taskRepository.findAll());
    }

    static List<String> addTask(String description, TaskRepository taskRepository) {
        List<String> errors = findDescriptionErrors(description);
        if (errors.isEmpty()) {
            taskRepository.add(description);
        }
        return errors;
    }

    static List<String> findDescriptionErrors(String description) {
        List<String> errors = new ArrayList<>();
        if (Task.isDescriptionBlank(description)) {
            errors.add("Description cannot be empty!");
        }
        if (Task.isDescriptionTooShort(description)) {
            errors.add("Description cannot be shorter than "
                    + Task.MIN_DESCRIPTION_LENGTH
                    + " characters!");
        }
        if (Task.isDescriptionTooLong(description)) {
            errors.add("Description cannot be longer than "
                    + Task.MAX_DESCRIPTION_LENGTH
                    + " characters!");
        }
        return errors;
    }

    private void printAllTasks(List<Task> tasks) {
        for (Task task : tasks) {
            output.println(formatTask(task));
        }
    }

    private static String formatTask(Task task) {
        return String.format(TASK_ROW_FORMAT, task.getId(), task.getDescription(), formatStatus(task));
    }

    private static String formatStatus(Task task) {
        return task.isDone() ? "[x]" : "[]";
    }
}

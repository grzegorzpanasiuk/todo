package com.grzegorzpanasiuk.console;

import com.grzegorzpanasiuk.core.Category;
import com.grzegorzpanasiuk.core.DescriptionError;
import com.grzegorzpanasiuk.core.MarkResult;
import com.grzegorzpanasiuk.core.Task;
import com.grzegorzpanasiuk.core.TaskService;
import io.vavr.control.Either;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
@Profile("console")
public class TaskConsole implements CommandLineRunner {

    private static final int DESCRIPTION_COLUMN_WIDTH = Task.MAX_DESCRIPTION_LENGTH;
    private static final String TASK_ROW_FORMAT =
            "Task: %03d"
                    + " | Description: %-" + DESCRIPTION_COLUMN_WIDTH + "." + DESCRIPTION_COLUMN_WIDTH + "s"
                    + " | Status: %-3.3s"
                    + " | Category: %s";

    private final TaskService taskService;
    private final Scanner scanner;
    private final PrintStream output;

    public TaskConsole(TaskService taskService, InputStream input, PrintStream output) {
        this.taskService = taskService;
        this.scanner = new Scanner(input);
        this.output = output;
    }

    @Override
    public void run(String... args) {
        Command command;

        do {
            output.println("Enter the command (type HELP for a list of allowed commands)");
            command = readTrimmedLine().map(Command::fromText).orElse(Command.EXIT);
            switch (command) {
                case ADD:
                    displayMessage("Description (" + Task.MIN_DESCRIPTION_LENGTH
                            + "-" + Task.MAX_DESCRIPTION_LENGTH + " characters): ", false);
                    Optional<String> description = readTrimmedLine();
                    if (description.isEmpty()) {
                        command = Command.EXIT;
                        break;
                    }
                    addTaskAndReport(description.orElseThrow());
                    break;
                case CATEGORIZE:
                    displayMessage("Assign category to task, enter task number: ", false);
                    Optional<String> taskToCategorize = readTrimmedLine();
                    if (taskToCategorize.isEmpty()) {
                        command = Command.EXIT;
                        break;
                    }
                    int taskNumberToBeCategorized;
                    try {
                        taskNumberToBeCategorized = Integer.parseInt(taskToCategorize.orElseThrow());
                    } catch (NumberFormatException e) {
                        displayMessage("You didn't enter a number!", true);
                        break;
                    }
                    displayMessage("Category " + List.of(Category.values()) + ": ", false);
                    Optional<String> categoryText = readTrimmedLine();
                    if (categoryText.isEmpty()) {
                        command = Command.EXIT;
                        break;
                    }
                    Optional<Category> parsedCategory = Category.fromText(categoryText.orElseThrow());
                    if (parsedCategory.isEmpty()) {
                        displayMessage("Unknown category, allowed categories are: " +
                                List.of(Category.values()), true);
                        break;
                    }
                    Category category = parsedCategory.orElseThrow();
                    boolean categoryAssigned = taskService.assignCategory(taskNumberToBeCategorized, category);
                    if (categoryAssigned) {
                        displayMessage("Task with number " + taskNumberToBeCategorized +
                                " was assigned to category " + category + ".", true);
                    } else {
                        displayMessage("Task with number " + taskNumberToBeCategorized +
                                " does not exist!", true);
                    }
                    break;
                case DELETE:
                    displayMessage("Delete task with number: ", false);
                    Optional<String> taskToDelete = readTrimmedLine();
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
                    boolean deleted = taskService.delete(taskNumberToBeDeleted);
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
                    List<Task> allTasks = taskService.findAll();
                    if (allTasks.isEmpty()) {
                        displayMessage("Task list is empty.", true);
                        break;
                    }
                    printAllTasks(allTasks);
                    break;
                case MARK:
                    displayMessage("Mark given task as done, enter task number: ", false);
                    Optional<String> taskToMarkAsDone = readTrimmedLine();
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

                    MarkResult result = taskService.markAsDone(taskNumberToBeMarked);
                    String message = switch (result) {
                        case MARKED ->
                                "Task with number " + taskNumberToBeMarked + " was marked as done.";
                        case ALREADY_DONE ->
                                "Task with number " + taskNumberToBeMarked + " was already marked as done!";
                        case NOT_FOUND ->
                                "Task with number " + taskNumberToBeMarked + " does not exist!";
                    };
                    displayMessage(message, true);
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
    private Optional<String> readTrimmedLine() {
        if (!scanner.hasNextLine()) {
            return Optional.empty();
        }
        return Optional.of(scanner.nextLine().trim());
    }

    private void displayMessage(String message, boolean addNewLine) {
        if (addNewLine) message += "\n";
        output.print(message);
    }

    private void addTaskAndReport(String description) {
        Either<List<DescriptionError>, Integer> result = taskService.add(description);
        if (result.isLeft()) {
            for (DescriptionError error : result.getLeft()) {
                displayMessage(toMessage(error), true);
            }
            return;
        }
        displayMessage("New task added.", true);
        printAllTasks(taskService.findAll());
    }

    private static String toMessage(DescriptionError error) {
        return switch (error) {
            case BLANK ->
                    "Description cannot be empty!";
            case TOO_SHORT ->
                    "Description cannot be shorter than " + Task.MIN_DESCRIPTION_LENGTH + " characters!";
            case TOO_LONG ->
                    "Description cannot be longer than " + Task.MAX_DESCRIPTION_LENGTH + " characters!";
        };
    }

    private void printAllTasks(List<Task> tasks) {
        for (Task task : tasks) {
            output.println(formatTask(task));
        }
    }

    private static String formatTask(Task task) {
        return String.format(TASK_ROW_FORMAT, task.getId(), task.getDescription(), formatStatus(task), formatCategory(task));
    }

    private static String formatStatus(Task task) {
        return task.isDone() ? "[x]" : "[]";
    }

    private static String formatCategory(Task task) {
        return task.getCategory().map(Category::name).orElse("-");
    }
}

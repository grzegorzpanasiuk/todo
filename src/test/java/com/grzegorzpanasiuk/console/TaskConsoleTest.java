package com.grzegorzpanasiuk.console;

import com.grzegorzpanasiuk.core.InMemoryTaskRepository;
import com.grzegorzpanasiuk.core.Task;
import com.grzegorzpanasiuk.core.TaskService;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertLinesMatch;

public class TaskConsoleTest {

    private static final String COMMAND_PROMPT = "Enter the command (type HELP for a list of allowed commands)";
    private static final String ADD_PROMPT = "Description (3-45 characters): ";
    private static final String CATEGORIZE_PROMPT = "Assign category to task, enter task number: ";
    private static final String CATEGORY_PROMPT = "Category [WORK, HOME, STUDY, HEALTH, SHOPPING]: ";
    private static final String MARK_PROMPT = "Mark given task as done, enter task number: ";
    private static final String DELETE_PROMPT = "Delete task with number: ";
    private static final String NOT_A_NUMBER = "You didn't enter a number!";
    private static final String GOODBYE = "Goodbye!";

    /**
     * The only test that compares console output character by character.
     * The other scenario tests use {@link org.junit.jupiter.api.Assertions#assertLinesMatch(java.util.List, java.util.List)},
     * which falls back to regex matching and would miss changes such as a missing "." or parentheses.
     */
    @Test
    public void run_addAndListScenario_printsExactOutput() {
        String output = runConsole("""
                LIST
                ADD
                Learn Java
                LIST
                EXIT
                """);

        assertEquals("""
                Enter the command (type HELP for a list of allowed commands)
                Task list is empty.
                Enter the command (type HELP for a list of allowed commands)
                Description (3-45 characters): New task added.
                Task: 001 | Description: Learn Java                                    | Status: []  | Category: -
                Enter the command (type HELP for a list of allowed commands)
                Task: 001 | Description: Learn Java                                    | Status: []  | Category: -
                Enter the command (type HELP for a list of allowed commands)
                Goodbye!
                """, output);
    }

    @Test
    public void run_invalidDescriptions_printsValidationErrors() {
        String tooShort = "a".repeat(Task.MIN_DESCRIPTION_LENGTH - 1);
        String tooLong = "a".repeat(Task.MAX_DESCRIPTION_LENGTH + 1);

        String output = runConsole("""
                ADD
                \s\s\s
                ADD
                %s
                ADD
                %s
                EXIT
                """.formatted(tooShort, tooLong));

        assertLinesMatch(List.of(
                COMMAND_PROMPT,
                ADD_PROMPT + "Description cannot be empty!",
                "Description cannot be shorter than 3 characters!",
                COMMAND_PROMPT,
                ADD_PROMPT + "Description cannot be shorter than 3 characters!",
                COMMAND_PROMPT,
                ADD_PROMPT + "Description cannot be longer than 45 characters!",
                COMMAND_PROMPT,
                GOODBYE
        ), output.lines().toList());
    }

    @Test
    public void run_categorizeCommand_printsMessageForEveryOutcome() {
        String output = runConsole("""
                ADD
                Learn Java
                CATEGORIZE
                1
                STUDY
                LIST
                CATEGORIZE
                2
                WORK
                CATEGORIZE
                abc
                CATEGORIZE
                1
                OTHER
                EXIT
                """);

        assertLinesMatch(List.of(
                ">> adding a task >>",
                CATEGORIZE_PROMPT + CATEGORY_PROMPT + "Task with number 1 was assigned to category STUDY.",
                COMMAND_PROMPT,
                "Task: 001 .* \\| Category: STUDY",
                COMMAND_PROMPT,
                CATEGORIZE_PROMPT + CATEGORY_PROMPT + "Task with number 2 does not exist!",
                COMMAND_PROMPT,
                CATEGORIZE_PROMPT + NOT_A_NUMBER,
                COMMAND_PROMPT,
                CATEGORIZE_PROMPT + CATEGORY_PROMPT + "Unknown category, allowed categories are: [WORK, HOME, STUDY, HEALTH, SHOPPING]",
                ">> exit >>"
        ), output.lines().toList());
    }

    @Test
    public void run_markCommand_printsMessageForEveryOutcome() {
        String output = runConsole("""
                ADD
                Learn Java
                MARK
                1
                MARK
                1
                MARK
                2
                MARK
                abc
                LIST
                EXIT
                """);

        assertLinesMatch(List.of(
                ">> adding a task >>",
                MARK_PROMPT + "Task with number 1 was marked as done.",
                COMMAND_PROMPT,
                MARK_PROMPT + "Task with number 1 was already marked as done!",
                COMMAND_PROMPT,
                MARK_PROMPT + "Task with number 2 does not exist!",
                COMMAND_PROMPT,
                MARK_PROMPT + NOT_A_NUMBER,
                COMMAND_PROMPT,
                "Task: 001 .*\\| Status: \\[x\\].*",
                ">> exit >>"
        ), output.lines().toList());
    }

    @Test
    public void run_deleteCommand_printsMessageForEveryOutcome() {
        String output = runConsole("""
                ADD
                Learn Java
                ADD
                Learn Spring
                DELETE
                1
                DELETE
                1
                DELETE
                abc
                LIST
                EXIT
                """);

        assertLinesMatch(List.of(
                ">> adding two tasks >>",
                DELETE_PROMPT + "Task with number 1 was deleted.",
                COMMAND_PROMPT,
                DELETE_PROMPT + "Task with number 1 does not exist!",
                COMMAND_PROMPT,
                DELETE_PROMPT + NOT_A_NUMBER,
                COMMAND_PROMPT,
                "Task: 002 \\| Description: Learn Spring .*",
                ">> exit >>"
        ), output.lines().toList());
    }

    @Test
    public void run_helpAndInvalidInput_printsAllowedCommands() {
        String output = runConsole("""
                HELP
                FOO
                
                EXIT
                """);

        assertLinesMatch(List.of(
                COMMAND_PROMPT,
                "Commands: [ADD, CATEGORIZE, DELETE, EXIT, HELP, LIST, MARK]",
                COMMAND_PROMPT,
                "Invalid command, allowed commands are: [ADD, CATEGORIZE, DELETE, EXIT, HELP, LIST, MARK]",
                COMMAND_PROMPT,
                "Invalid command, allowed commands are: [ADD, CATEGORIZE, DELETE, EXIT, HELP, LIST, MARK]",
                COMMAND_PROMPT,
                GOODBYE
        ), output.lines().toList());
    }

    @Test
    public void run_commandsInMixedCaseWithSpaces_recognizesCommands() {
        String output = runConsole("""
                  list \s
                exit
                """);

        assertLinesMatch(List.of(
                COMMAND_PROMPT,
                "Task list is empty.",
                COMMAND_PROMPT,
                GOODBYE
        ), output.lines().toList());
    }

    @Test
    public void run_endOfInputDuringCommand_saysGoodbye() {
        String output = runConsole("""
                ADD
                Learn Java
                MARK
                """);

        assertLinesMatch(List.of(
                ">> adding a task >>",
                MARK_PROMPT + GOODBYE
        ), output.lines().toList());
    }

    private static String runConsole(String input) {
        ByteArrayOutputStream screen = new ByteArrayOutputStream();
        TaskConsole console = new TaskConsole(
                new TaskService(InMemoryTaskRepository.empty()),
                new ByteArrayInputStream(input.getBytes()),
                new PrintStream(screen));

        console.run();

        return screen.toString();
    }
}

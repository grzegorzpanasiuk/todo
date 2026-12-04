package com.grzegorzpanasiuk;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TaskConsoleTest {
    @Test
    public void readTrimmedLine_lineWithSurroundingSpaces_returnsTrimmedLine() {
        Scanner scanner = new Scanner("  Learn Java   \n");

        Optional<String> line = TaskConsole.readTrimmedLine(scanner);

        assertEquals(Optional.of("Learn Java"), line);
    }

    @Test
    public void readTrimmedLine_emptyLine_returnsEmptyText() {
        Scanner scanner = new Scanner("\n");

        Optional<String> line = TaskConsole.readTrimmedLine(scanner);

        assertEquals(Optional.of(""), line);
    }

    @Test
    public void readTrimmedLine_endOfInput_returnsEmptyOptional() {
        Scanner scanner = new Scanner("");

        Optional<String> line = TaskConsole.readTrimmedLine(scanner);

        assertTrue(line.isEmpty());
    }

    @Test
    public void run_listCommand_printsEmptyMessageOrTasks() {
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
                Task: 001 | Description: Learn Java                                    | Status: []\s
                Enter the command (type HELP for a list of allowed commands)
                Task: 001 | Description: Learn Java                                    | Status: []\s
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

        assertEquals("""
                Enter the command (type HELP for a list of allowed commands)
                Description (3-45 characters): Description cannot be empty!
                Description cannot be shorter than 3 characters!
                Enter the command (type HELP for a list of allowed commands)
                Description (3-45 characters): Description cannot be shorter than 3 characters!
                Enter the command (type HELP for a list of allowed commands)
                Description (3-45 characters): Description cannot be longer than 45 characters!
                Enter the command (type HELP for a list of allowed commands)
                Goodbye!
                """, output);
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

        assertEquals("""
                Enter the command (type HELP for a list of allowed commands)
                Description (3-45 characters): New task added.
                Task: 001 | Description: Learn Java                                    | Status: []\s
                Enter the command (type HELP for a list of allowed commands)
                Mark given task as done, enter task number: Task with number 1 was marked as done.
                Enter the command (type HELP for a list of allowed commands)
                Mark given task as done, enter task number: Task with number 1 was already marked as done!
                Enter the command (type HELP for a list of allowed commands)
                Mark given task as done, enter task number: Task with number 2 does not exist!
                Enter the command (type HELP for a list of allowed commands)
                Mark given task as done, enter task number: You didn't enter a number!
                Enter the command (type HELP for a list of allowed commands)
                Task: 001 | Description: Learn Java                                    | Status: [x]
                Enter the command (type HELP for a list of allowed commands)
                Goodbye!
                """, output);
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

        assertEquals("""
                Enter the command (type HELP for a list of allowed commands)
                Description (3-45 characters): New task added.
                Task: 001 | Description: Learn Java                                    | Status: []\s
                Enter the command (type HELP for a list of allowed commands)
                Description (3-45 characters): New task added.
                Task: 001 | Description: Learn Java                                    | Status: []\s
                Task: 002 | Description: Learn Spring                                  | Status: []\s
                Enter the command (type HELP for a list of allowed commands)
                Delete task with number: Task with number 1 was deleted.
                Enter the command (type HELP for a list of allowed commands)
                Delete task with number: Task with number 1 does not exist!
                Enter the command (type HELP for a list of allowed commands)
                Delete task with number: You didn't enter a number!
                Enter the command (type HELP for a list of allowed commands)
                Task: 002 | Description: Learn Spring                                  | Status: []\s
                Enter the command (type HELP for a list of allowed commands)
                Goodbye!
                """, output);
    }

    @Test
    public void run_helpAndInvalidInput_printsAllowedCommands() {
        String output = runConsole("""
                HELP
                FOO
                
                EXIT
                """);

        assertEquals("""
                Enter the command (type HELP for a list of allowed commands)
                Commands: [ADD, DELETE, EXIT, HELP, LIST, MARK]
                Enter the command (type HELP for a list of allowed commands)
                Invalid command, allowed commands are: [ADD, DELETE, EXIT, HELP, LIST, MARK]
                Enter the command (type HELP for a list of allowed commands)
                Invalid command, allowed commands are: [ADD, DELETE, EXIT, HELP, LIST, MARK]
                Enter the command (type HELP for a list of allowed commands)
                Goodbye!
                """, output);
    }

    @Test
    public void run_commandsInMixedCaseWithSpaces_recognizesCommands() {
        String output = runConsole("""
                  list \s
                exit
                """);

        assertEquals("""
                Enter the command (type HELP for a list of allowed commands)
                Task list is empty.
                Enter the command (type HELP for a list of allowed commands)
                Goodbye!
                """, output);
    }

    @Test
    public void run_endOfInputDuringCommand_saysGoodbye() {
        String output = runConsole("""
                ADD
                Learn Java
                MARK
                """);

        assertEquals("""
                Enter the command (type HELP for a list of allowed commands)
                Description (3-45 characters): New task added.
                Task: 001 | Description: Learn Java                                    | Status: []\s
                Enter the command (type HELP for a list of allowed commands)
                Mark given task as done, enter task number: Goodbye!
                """, output);
    }

    private static String runConsole(String input) {
        ByteArrayOutputStream screen = new ByteArrayOutputStream();
        TaskConsole console = new TaskConsole(
                new TaskService(TaskRepository.empty()),
                new ByteArrayInputStream(input.getBytes()),
                new PrintStream(screen));

        console.run();

        return screen.toString();
    }
}

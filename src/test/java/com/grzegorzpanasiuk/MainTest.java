package com.grzegorzpanasiuk;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class MainTest {

    @Test
    public void emptyDescriptionHasEmptyAndTooShortErrors() {
        List<String> errors = Main.findDescriptionErrors("");

        assertEquals(List.of(
                "Description cannot be empty!",
                "Description cannot be shorter than " + Task.MIN_DESCRIPTION_LENGTH + " characters!"
        ), errors);
    }

    @Test
    public void validDescriptionHasNoErrors() {
        List<String> errors = Main.findDescriptionErrors("Learn Java");

        assertTrue(errors.isEmpty());
    }

    @Test
    public void tooShortDescriptionHasOnlyTooShortError() {
        List<String> errors = Main.findDescriptionErrors("a".repeat(Task.MIN_DESCRIPTION_LENGTH - 1));

        assertEquals(List.of(
                "Description cannot be shorter than " + Task.MIN_DESCRIPTION_LENGTH + " characters!"
        ), errors);
    }

    @Test
    public void tooLongDescriptionHasOnlyTooLongError() {
        List<String> errors = Main.findDescriptionErrors("a".repeat(Task.MAX_DESCRIPTION_LENGTH + 1));

        assertEquals(List.of(
                "Description cannot be longer than " + Task.MAX_DESCRIPTION_LENGTH + " characters!"
        ), errors);
    }

    @Test
    public void validDescriptionIsAddedToTasks() {
        TaskRepository taskRepository = TaskRepository.empty();
        String description = "Learn Java";

        List<String> errors = Main.addTask(description, taskRepository);

        assertTrue(errors.isEmpty());
        assertEquals(1, taskRepository.findAll().size());
        assertEquals(description, taskRepository.findAll().getFirst().getDescription());
    }

    @Test
    public void emptyDescriptionIsNotAdded() {
        TaskRepository taskRepository = TaskRepository.empty();

        List<String> errors = Main.addTask("", taskRepository);

        assertTrue(taskRepository.findAll().isEmpty());
        assertTrue(errors.contains("Description cannot be empty!"));
    }

    @Test
    public void readTrimmedLineRemovesSurroundingWhitespace() {
        Scanner scanner = new Scanner("  Learn Java   \n");

        Optional<String> line = Main.readTrimmedLine(scanner);

        assertEquals(Optional.of("Learn Java"), line);
    }

    @Test
    public void readTrimmedLineReturnsEmptyTextForEmptyLine() {
        Scanner scanner = new Scanner("\n");

        Optional<String> line = Main.readTrimmedLine(scanner);

        assertEquals(Optional.of(""), line);
    }

    @Test
    public void readTrimmedLineReturnsEmptyWhenInputHasEnded() {
        Scanner scanner = new Scanner("");

        Optional<String> line = Main.readTrimmedLine(scanner);

        assertTrue(line.isEmpty());
    }
}

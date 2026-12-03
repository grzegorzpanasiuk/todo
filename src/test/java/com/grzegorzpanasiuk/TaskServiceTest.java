package com.grzegorzpanasiuk;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {
    @Test
    public void emptyDescriptionHasEmptyAndTooShortErrors() {
        TaskService taskService = new TaskService(TaskRepository.empty());

        List<String> errors = taskService.add("");

        assertEquals(List.of(
                "Description cannot be empty!",
                "Description cannot be shorter than " + Task.MIN_DESCRIPTION_LENGTH + " characters!"
        ), errors);
    }

    @Test
    public void tooShortDescriptionHasOnlyTooShortError() {
        TaskService taskService = new TaskService(TaskRepository.empty());

        List<String> errors = taskService.add("a".repeat(Task.MIN_DESCRIPTION_LENGTH - 1));

        assertEquals(List.of(
                "Description cannot be shorter than " + Task.MIN_DESCRIPTION_LENGTH + " characters!"
        ), errors);
    }

    @Test
    public void tooLongDescriptionHasOnlyTooLongError() {
        TaskService taskService = new TaskService(TaskRepository.empty());

        List<String> errors = taskService.add("a".repeat(Task.MAX_DESCRIPTION_LENGTH + 1));

        assertEquals(List.of(
                "Description cannot be longer than " + Task.MAX_DESCRIPTION_LENGTH + " characters!"
        ), errors);
    }

    @Test
    public void validDescriptionIsAddedToTasks() {
        TaskRepository taskRepository = TaskRepository.empty();
        String description = "Learn Java";

        List<String> errors = new TaskService(taskRepository).add(description);

        assertTrue(errors.isEmpty());
        assertEquals(1, taskRepository.findAll().size());
        assertEquals(description, taskRepository.findAll().getFirst().getDescription());
    }

    @Test
    public void emptyDescriptionIsNotAdded() {
        TaskRepository taskRepository = TaskRepository.empty();

        List<String> errors = new TaskService(taskRepository).add("");

        assertTrue(taskRepository.findAll().isEmpty());
        assertTrue(errors.contains("Description cannot be empty!"));
    }

}
package com.grzegorzpanasiuk;

import io.vavr.control.Either;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {
    @Test
    public void emptyDescriptionHasEmptyAndTooShortErrors() {
        TaskService taskService = new TaskService(TaskRepository.empty());

        List<String> errors = taskService.add("").getLeft();

        assertEquals(List.of(
                "Description cannot be empty!",
                "Description cannot be shorter than " + Task.MIN_DESCRIPTION_LENGTH + " characters!"
        ), errors);
    }

    @Test
    public void tooShortDescriptionHasOnlyTooShortError() {
        TaskService taskService = new TaskService(TaskRepository.empty());

        List<String> errors = taskService.add("a".repeat(Task.MIN_DESCRIPTION_LENGTH - 1)).getLeft();

        assertEquals(List.of(
                "Description cannot be shorter than " + Task.MIN_DESCRIPTION_LENGTH + " characters!"
        ), errors);
    }

    @Test
    public void tooLongDescriptionHasOnlyTooLongError() {
        TaskService taskService = new TaskService(TaskRepository.empty());

        List<String> errors = taskService.add("a".repeat(Task.MAX_DESCRIPTION_LENGTH + 1)).getLeft();

        assertEquals(List.of(
                "Description cannot be longer than " + Task.MAX_DESCRIPTION_LENGTH + " characters!"
        ), errors);
    }

    @Test
    public void emptyDescriptionIsNotAdded() {
        TaskRepository taskRepository = TaskRepository.empty();

        List<String> errors = new TaskService(taskRepository).add("").getLeft();

        assertTrue(taskRepository.findAll().isEmpty());
        assertTrue(errors.contains("Description cannot be empty!"));
    }

    @Test
    public void validDescriptionIsAddedToTasks() {
        TaskRepository taskRepository = TaskRepository.empty();
        String description = "Learn Java";

        Either<List<String>, Integer> result = new TaskService(taskRepository).add(description);

        assertTrue(result.isRight());
        assertEquals(taskRepository.findAll().getFirst().getId(), result.get());
        assertEquals(description, taskRepository.findAll().getFirst().getDescription());
    }

    @Test
    public void findAllReturnsAddedTasks() {
        TaskService taskService = new TaskService(TaskRepository.empty());
        String description = "Learn Java";
        taskService.add(description);

        List<Task> tasks = taskService.findAll();

        assertEquals(1, tasks.size());
        assertEquals(description, tasks.getFirst().getDescription());
    }

    @Test
    public void deletingAddedTaskRemovesItAndReturnsTrue() {
        TaskService taskService = new TaskService(TaskRepository.empty());
        int id = taskService.add("Learn Java").get();

        boolean deleted = taskService.delete(id);

        assertTrue(deleted);
        assertTrue(taskService.findAll().isEmpty());
    }

    @Test
    public void deletingNonExistentTaskReturnsFalse() {
        TaskService taskService = new TaskService(TaskRepository.empty());

        boolean deleted = taskService.delete(1);

        assertFalse(deleted);
    }

    @Test
    public void markingAddedTaskReturnsMarkedAndMarksIt() {
        TaskService taskService = new TaskService(TaskRepository.empty());
        int id = taskService.add("Learn Java").get();

        MarkResult markResult = taskService.markAsDone(id);

        assertSame(MarkResult.MARKED, markResult);
        assertTrue(taskService.findAll().getFirst().isDone());
    }

    @Test
    public void markingTaskTwiceReturnsAlreadyDone() {
        TaskService taskService = new TaskService(TaskRepository.empty());
        int id = taskService.add("Learn Java").get();
        taskService.markAsDone(id);

        MarkResult markResult = taskService.markAsDone(id);

        assertSame(MarkResult.ALREADY_DONE, markResult);
    }

    @Test
    public void markingNonExistentTaskReturnsNotFound() {
        TaskService taskService = new TaskService(TaskRepository.empty());
        int id = taskService.add("Learn Java").get();

        MarkResult markResult = taskService.markAsDone(id + 1);

        assertSame(MarkResult.NOT_FOUND, markResult);
    }
}
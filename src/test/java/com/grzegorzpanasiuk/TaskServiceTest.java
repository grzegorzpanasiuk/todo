package com.grzegorzpanasiuk;

import io.vavr.control.Either;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {
    @Test
    public void add_emptyDescription_returnsBlankAndTooShortErrors() {
        TaskService taskService = new TaskService(TaskRepository.empty());

        List<DescriptionError> errors = taskService.add("").getLeft();

        assertEquals(List.of(DescriptionError.BLANK, DescriptionError.TOO_SHORT), errors);
    }

    @Test
    public void add_tooShortDescription_returnsOnlyTooShortError() {
        TaskService taskService = new TaskService(TaskRepository.empty());

        List<DescriptionError> errors = taskService.add("a".repeat(Task.MIN_DESCRIPTION_LENGTH - 1)).getLeft();

        assertEquals(List.of(DescriptionError.TOO_SHORT), errors);
    }

    @Test
    public void add_tooLongDescription_returnsOnlyTooLongError() {
        TaskService taskService = new TaskService(TaskRepository.empty());

        List<DescriptionError> errors = taskService.add("a".repeat(Task.MAX_DESCRIPTION_LENGTH + 1)).getLeft();

        assertEquals(List.of(DescriptionError.TOO_LONG), errors);
    }

    @Test
    public void add_emptyDescription_doesNotStoreTask() {
        TaskRepository taskRepository = TaskRepository.empty();

        List<DescriptionError> errors = new TaskService(taskRepository).add("").getLeft();

        assertTrue(taskRepository.findAll().isEmpty());
        assertTrue(errors.contains(DescriptionError.BLANK));
    }

    @Test
    public void add_validDescription_storesTaskAndReturnsItsId() {
        TaskRepository taskRepository = TaskRepository.empty();
        String description = "Learn Java";

        Either<List<DescriptionError>, Integer> result = new TaskService(taskRepository).add(description);

        assertTrue(result.isRight());
        assertEquals(taskRepository.findAll().getFirst().getId(), result.get());
        assertEquals(description, taskRepository.findAll().getFirst().getDescription());
    }

    @Test
    public void findAll_afterAdd_returnsAddedTask() {
        TaskService taskService = new TaskService(TaskRepository.empty());
        String description = "Learn Java";
        taskService.add(description);

        List<Task> tasks = taskService.findAll();

        assertEquals(1, tasks.size());
        assertEquals(description, tasks.getFirst().getDescription());
    }

    @Test
    public void delete_existingTask_removesItAndReturnsTrue() {
        TaskService taskService = new TaskService(TaskRepository.empty());
        int id = taskService.add("Learn Java").get();

        boolean deleted = taskService.delete(id);

        assertTrue(deleted);
        assertTrue(taskService.findAll().isEmpty());
    }

    @Test
    public void delete_nonExistentTask_returnsFalse() {
        TaskService taskService = new TaskService(TaskRepository.empty());

        boolean deleted = taskService.delete(1);

        assertFalse(deleted);
    }

    @Test
    public void markAsDone_notDoneTask_marksItAndReturnsMarked() {
        TaskService taskService = new TaskService(TaskRepository.empty());
        int id = taskService.add("Learn Java").get();

        MarkResult markResult = taskService.markAsDone(id);

        assertSame(MarkResult.MARKED, markResult);
        assertTrue(taskService.findAll().getFirst().isDone());
    }

    @Test
    public void markAsDone_alreadyDoneTask_returnsAlreadyDone() {
        TaskService taskService = new TaskService(TaskRepository.empty());
        int id = taskService.add("Learn Java").get();
        taskService.markAsDone(id);

        MarkResult markResult = taskService.markAsDone(id);

        assertSame(MarkResult.ALREADY_DONE, markResult);
    }

    @Test
    public void markAsDone_nonExistentTask_returnsNotFound() {
        TaskService taskService = new TaskService(TaskRepository.empty());
        int id = taskService.add("Learn Java").get();

        MarkResult markResult = taskService.markAsDone(id + 1);

        assertSame(MarkResult.NOT_FOUND, markResult);
    }
}
package com.grzegorzpanasiuk.core;

import io.vavr.control.Either;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    private final TaskService taskService = new TaskService(InMemoryTaskRepository.empty());

    @Test
    void add_emptyDescription_returnsBlankAndTooShortErrors() {
        List<DescriptionError> errors = taskService.add("").getLeft();

        assertEquals(List.of(DescriptionError.BLANK, DescriptionError.TOO_SHORT), errors);
    }

    @Test
    void add_tooShortDescription_returnsOnlyTooShortError() {
        String tooShort = "a".repeat(Task.MIN_DESCRIPTION_LENGTH - 1);

        List<DescriptionError> errors = taskService.add(tooShort).getLeft();

        assertEquals(List.of(DescriptionError.TOO_SHORT), errors);
    }

    @Test
    void add_tooLongDescription_returnsOnlyTooLongError() {
        String tooLong = "a".repeat(Task.MAX_DESCRIPTION_LENGTH + 1);

        List<DescriptionError> errors = taskService.add(tooLong).getLeft();

        assertEquals(List.of(DescriptionError.TOO_LONG), errors);
    }

    @Test
    void add_emptyDescription_doesNotStoreTask() {
        taskService.add("");

        assertTrue(taskService.findAll().isEmpty());
    }

    @Test
    void add_validDescription_storesAndReturnsTask() {
        String description = "Learn Java";

        Either<List<DescriptionError>, Task> result = taskService.add(description);

        assertTrue(result.isRight());
        Task returnedTask = result.get();
        Task storedTask = taskService.findAll().getFirst();
        assertEquals(storedTask.getId(), returnedTask.getId());
        assertEquals(description, returnedTask.getDescription());
    }

    @Test
    void findAll_afterAdd_returnsAddedTask() {
        String description = "Learn Java";
        taskService.add(description);

        List<Task> tasks = taskService.findAll();

        assertEquals(1, tasks.size());
        assertEquals(description, tasks.getFirst().getDescription());
    }

    @Test
    void delete_existingTask_removesItAndReturnsTrue() {
        int id = taskService.add("Learn Java").get().getId();

        boolean deleted = taskService.delete(id);

        assertTrue(deleted);
        assertTrue(taskService.findAll().isEmpty());
    }

    @Test
    void delete_nonExistentTask_returnsFalse() {
        int id = taskService.add("Learn Java").get().getId();

        boolean deleted = taskService.delete(id + 1);

        assertFalse(deleted);
    }

    @Test
    void markAsDone_notDoneTask_marksItAndReturnsMarked() {
        int id = taskService.add("Learn Java").get().getId();

        MarkResult markResult = taskService.markAsDone(id);

        assertSame(MarkResult.MARKED, markResult);
        assertTrue(taskService.findAll().getFirst().isDone());
    }

    @Test
    void markAsDone_alreadyDoneTask_returnsAlreadyDone() {
        int id = taskService.add("Learn Java").get().getId();
        taskService.markAsDone(id);

        MarkResult markResult = taskService.markAsDone(id);

        assertSame(MarkResult.ALREADY_DONE, markResult);
    }

    @Test
    void markAsDone_nonExistentTask_returnsNotFound() {
        int id = taskService.add("Learn Java").get().getId();

        MarkResult markResult = taskService.markAsDone(id + 1);

        assertSame(MarkResult.NOT_FOUND, markResult);
    }

    @Test
    void assignCategory_existingTask_setsCategoryAndReturnsTrue() {
        int id = taskService.add("Learn Java").get().getId();

        boolean categoryAssigned = taskService.assignCategory(id, Category.WORK);

        assertTrue(categoryAssigned);
        assertEquals(Optional.of(Category.WORK), taskService.findAll().getFirst().getCategory());
    }

    @Test
    void assignCategory_nonExistentTask_returnsFalse() {
        int id = taskService.add("Learn Java").get().getId();

        boolean categoryAssigned = taskService.assignCategory(id + 1, Category.WORK);

        assertFalse(categoryAssigned);
    }
}
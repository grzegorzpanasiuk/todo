package com.grzegorzpanasiuk.core;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryTaskRepositoryTest {

    @Test
    public void findAll_newRepository_returnsEmptyList() {
        InMemoryTaskRepository taskRepository = InMemoryTaskRepository.empty();

        List<Task> tasks = taskRepository.findAll();

        assertTrue(tasks.isEmpty());
    }

    @Test
    public void add_description_taskIsReturnedByFindAll() {
        InMemoryTaskRepository taskRepository = InMemoryTaskRepository.empty();
        String description = "Learn Java";

        taskRepository.add(description);

        List<Task> tasks = taskRepository.findAll();
        assertEquals(1, tasks.size());
        assertEquals(description, tasks.getFirst().getDescription());
    }

    @Test
    public void add_description_returnsIdOfAddedTask() {
        InMemoryTaskRepository taskRepository = InMemoryTaskRepository.empty();

        int id = taskRepository.add("Learn TDD");

        assertEquals(taskRepository.findAll().getFirst().getId(), id);
    }

    @Test
    public void findAll_modificationAttempt_throwsUnsupportedOperationException() {
        InMemoryTaskRepository taskRepository = InMemoryTaskRepository.empty();
        taskRepository.add("Task 1");

        List<Task> tasks = taskRepository.findAll();

        assertThrows(UnsupportedOperationException.class, tasks::removeFirst);
    }

    @Test
    public void deleteById_existingTask_removesTask() {
        InMemoryTaskRepository taskRepository = InMemoryTaskRepository.empty();
        int id = taskRepository.add("Task 1");

        taskRepository.deleteById(id);

        assertTrue(taskRepository.findAll().isEmpty());
    }

    @Test
    public void deleteById_existingTask_returnsTrue() {
        InMemoryTaskRepository taskRepository = InMemoryTaskRepository.empty();
        int id = taskRepository.add("Task 2");

        boolean deleted = taskRepository.deleteById(id);

        assertTrue(deleted);
    }

    @Test
    public void deleteById_nonExistentTask_returnsFalse() {
        InMemoryTaskRepository taskRepository = InMemoryTaskRepository.empty();

        boolean deleted = taskRepository.deleteById(1);

        assertFalse(deleted);
    }

    @Test
    public void findById_idAmongManyTasks_returnsMatchingTask() {
        InMemoryTaskRepository taskRepository = InMemoryTaskRepository.empty();
        String secondDescription = "Task 2";
        taskRepository.add("Task 1");
        int secondId = taskRepository.add(secondDescription);

        Optional<Task> found = taskRepository.findById(secondId);

        assertEquals(secondDescription, found.orElseThrow().getDescription());
    }

    @Test
    public void findById_nonExistentId_returnsEmpty() {
        InMemoryTaskRepository taskRepository = InMemoryTaskRepository.empty();
        int existingId = taskRepository.add("Task 1");
        int missingId = existingId + 1;

        Optional<Task> found = taskRepository.findById(missingId);

        assertTrue(found.isEmpty());
    }

    @Test
    public void add_separateRepositories_eachNumbersTasksFromOne() {
        InMemoryTaskRepository firstRepository = InMemoryTaskRepository.empty();
        firstRepository.add("Task 1");
        InMemoryTaskRepository secondRepository = InMemoryTaskRepository.empty();

        secondRepository.add("Task 2");

        assertEquals(1, secondRepository.findAll().getFirst().getId());
    }
}

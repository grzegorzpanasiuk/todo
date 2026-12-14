package com.grzegorzpanasiuk;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class TaskRepositoryTest {

    @Test
    public void findAll_newRepository_returnsEmptyList() {
        TaskRepository taskRepository = TaskRepository.empty();

        List<Task> tasks = taskRepository.findAll();

        assertTrue(tasks.isEmpty());
    }

    @Test
    public void add_description_taskIsReturnedByFindAll() {
        TaskRepository taskRepository = TaskRepository.empty();
        String description = "Learn Java";

        taskRepository.add(description);

        List<Task> tasks = taskRepository.findAll();
        assertEquals(1, tasks.size());
        assertEquals(description, tasks.getFirst().getDescription());
    }

    @Test
    public void add_description_returnsIdOfAddedTask() {
        TaskRepository taskRepository = TaskRepository.empty();

        int id = taskRepository.add("Learn TDD");

        assertEquals(taskRepository.findAll().getFirst().getId(), id);
    }

    @Test
    public void findAll_modificationAttempt_throwsUnsupportedOperationException() {
        TaskRepository taskRepository = TaskRepository.empty();
        taskRepository.add("Task 1");

        List<Task> tasks = taskRepository.findAll();

        assertThrows(UnsupportedOperationException.class, tasks::removeFirst);
    }

    @Test
    public void deleteById_existingTask_removesTask() {
        TaskRepository taskRepository = TaskRepository.empty();
        int id = taskRepository.add("Task 1");

        taskRepository.deleteById(id);

        assertTrue(taskRepository.findAll().isEmpty());
    }

    @Test
    public void deleteById_existingTask_returnsTrue() {
        TaskRepository taskRepository = TaskRepository.empty();
        int id = taskRepository.add("Task 2");

        boolean deleted = taskRepository.deleteById(id);

        assertTrue(deleted);
    }

    @Test
    public void deleteById_nonExistentTask_returnsFalse() {
        TaskRepository taskRepository = TaskRepository.empty();

        boolean deleted = taskRepository.deleteById(1);

        assertFalse(deleted);
    }

    @Test
    public void findById_idAmongManyTasks_returnsMatchingTask() {
        TaskRepository taskRepository = TaskRepository.empty();
        String secondDescription = "Task 2";
        taskRepository.add("Task 1");
        int secondId = taskRepository.add(secondDescription);

        Optional<Task> found = taskRepository.findById(secondId);

        assertEquals(secondDescription, found.orElseThrow().getDescription());
    }

    @Test
    public void findById_nonExistentId_returnsEmpty() {
        TaskRepository taskRepository = TaskRepository.empty();
        int existingId = taskRepository.add("Task 1");
        int missingId = existingId + 1;

        Optional<Task> found = taskRepository.findById(missingId);

        assertTrue(found.isEmpty());
    }

    @Test
    public void add_separateRepositories_eachNumbersTasksFromOne() {
        TaskRepository firstRepository = TaskRepository.empty();
        firstRepository.add("Task 1");
        TaskRepository secondRepository = TaskRepository.empty();

        secondRepository.add("Task 2");

        assertEquals(1, secondRepository.findAll().getFirst().getId());
    }
}

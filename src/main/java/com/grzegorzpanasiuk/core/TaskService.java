package com.grzegorzpanasiuk.core;

import io.vavr.control.Either;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Either<List<DescriptionError>, Task> add(String description) {
        List<DescriptionError> errors = findDescriptionErrors(description);
        if (errors.isEmpty()) {
            return Either.right(taskRepository.add(description));
        }
        return Either.left(errors);
    }

    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    /** @return {@code true} if the task was removed, {@code false} if no task has this id */
    public boolean delete(int id) {
        return taskRepository.deleteById(id);
    }

    public MarkResult markAsDone(int id) {
        Optional<Task> found = taskRepository.findById(id);
        if (found.isEmpty()) {
            return MarkResult.NOT_FOUND;
        }
        return found.orElseThrow().markAsDone() ? MarkResult.MARKED : MarkResult.ALREADY_DONE;
    }

    public boolean assignCategory(int id, Category category) {
        Optional<Task> found = taskRepository.findById(id);
        if (found.isEmpty()) {
            return false;
        }
        found.orElseThrow().assignCategory(category);
        return true;
    }

    private static List<DescriptionError> findDescriptionErrors(String description) {
        List<DescriptionError> errors = new ArrayList<>();
        if (Task.isDescriptionBlank(description)) {
            errors.add(DescriptionError.BLANK);
        }
        if (Task.isDescriptionTooShort(description)) {
            errors.add(DescriptionError.TOO_SHORT);
        }
        if (Task.isDescriptionTooLong(description)) {
            errors.add(DescriptionError.TOO_LONG);
        }
        return errors;
    }
}

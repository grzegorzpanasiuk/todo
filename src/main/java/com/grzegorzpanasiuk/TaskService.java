package com.grzegorzpanasiuk;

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

    Either<List<DescriptionError>, Integer> add(String description) {
        List<DescriptionError> errors = findDescriptionErrors(description);
        if (errors.isEmpty()) {
            return Either.right(taskRepository.add(description));
        }
        return Either.left(errors);
    }

    List<Task> findAll() {
        return taskRepository.findAll();
    }

    boolean delete(int id) {
        return taskRepository.deleteById(id);
    }

    MarkResult markAsDone(int id) {
        Optional<Task> found = taskRepository.findById(id);
        if (found.isEmpty()) {
            return MarkResult.NOT_FOUND;
        }
        return found.orElseThrow().markAsDone() ? MarkResult.MARKED : MarkResult.ALREADY_DONE;
    }

    boolean assignCategory(int id, Category category) {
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

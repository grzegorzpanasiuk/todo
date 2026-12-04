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

    Either<List<String>, Integer> add(String description) {
        List<String> errors = findDescriptionErrors(description);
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

    private static List<String> findDescriptionErrors(String description) {
        List<String> errors = new ArrayList<>();
        if (Task.isDescriptionBlank(description)) {
            errors.add("Description cannot be empty!");
        }
        if (Task.isDescriptionTooShort(description)) {
            errors.add("Description cannot be shorter than "
                    + Task.MIN_DESCRIPTION_LENGTH
                    + " characters!");
        }
        if (Task.isDescriptionTooLong(description)) {
            errors.add("Description cannot be longer than "
                    + Task.MAX_DESCRIPTION_LENGTH
                    + " characters!");
        }
        return errors;
    }
}

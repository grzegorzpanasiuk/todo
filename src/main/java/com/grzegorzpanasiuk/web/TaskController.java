package com.grzegorzpanasiuk.web;

import com.grzegorzpanasiuk.core.DescriptionError;
import com.grzegorzpanasiuk.core.Task;
import com.grzegorzpanasiuk.core.TaskService;
import io.vavr.control.Either;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
class TaskController {
    private final TaskService taskService;

    TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/tasks")
    List<TaskResponse> getTasks() {
        return taskService.findAll()
                .stream()
                .map(TaskController::toResponse)
                .toList();
    }

    @PostMapping("/tasks")
    ResponseEntity<?> addTask(@RequestBody AddTaskRequest request) {
        Either<List<DescriptionError>, Task> result = taskService.add(request.description());
        if (result.isLeft()) {
            return ResponseEntity
                    .badRequest()
                    .body(toErrorResponse(result.getLeft()));
        }
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(result.get()));
    }

    @DeleteMapping("/tasks/{id}")
    ResponseEntity<Void> deleteTask(@PathVariable int id) {
        if (taskService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private static TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getDescription(),
                task.isDone(),
                task.getCategory().orElse(null));
    }

    private static ErrorResponse toErrorResponse(List<DescriptionError> errors) {
        List<ValidationError> validationErrors = errors.stream()
                .map(error -> new ValidationError("description", error))
                .toList();
        return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), validationErrors);
    }
}

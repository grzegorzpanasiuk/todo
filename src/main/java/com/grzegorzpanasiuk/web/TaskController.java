package com.grzegorzpanasiuk.web;

import com.grzegorzpanasiuk.core.Task;
import com.grzegorzpanasiuk.core.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
    ResponseEntity<TaskResponse> addTask(@RequestBody AddTaskRequest request) {
        Task task = taskService.add(request.description()).get();
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(task));
    }

    private static TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getDescription(),
                task.isDone(),
                task.getCategory().orElse(null));
    }
}

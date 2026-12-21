package com.grzegorzpanasiuk.web;

import com.grzegorzpanasiuk.core.Task;
import com.grzegorzpanasiuk.core.TaskService;
import org.springframework.web.bind.annotation.GetMapping;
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

    private static TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getDescription(),
                task.isDone(),
                task.getCategory().orElse(null));
    }
}

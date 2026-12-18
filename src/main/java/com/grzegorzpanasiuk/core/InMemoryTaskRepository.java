package com.grzegorzpanasiuk.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class InMemoryTaskRepository implements TaskRepository {
    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    private InMemoryTaskRepository() {
    }

    public static InMemoryTaskRepository empty() {
        return new InMemoryTaskRepository();
    }

    @Override
    public List<Task> findAll() {
        return Collections.unmodifiableList(tasks);
    }

    @Override
    public int add(String description) {
        Task newTask = new Task(nextId, description);
        tasks.add(newTask);
        nextId++;
        return newTask.getId();
    }

    @Override
    public boolean deleteById(int id) {
        return tasks.removeIf(task -> task.getId() == id);
    }

    @Override
    public Optional<Task> findById(int id) {
        return tasks
                .stream()
                .filter(task -> task.getId() == id)
                .findFirst();
    }
}

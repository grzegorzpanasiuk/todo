package com.grzegorzpanasiuk.core;

import java.util.ArrayList;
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
    public synchronized List<Task> findAll() {
        return List.copyOf(tasks);
    }

    @Override
    public synchronized int add(String description) {
        Task newTask = new Task(nextId, description);
        tasks.add(newTask);
        nextId++;
        return newTask.getId();
    }

    @Override
    public synchronized boolean deleteById(int id) {
        return tasks.removeIf(task -> task.getId() == id);
    }

    @Override
    public synchronized Optional<Task> findById(int id) {
        return tasks
                .stream()
                .filter(task -> task.getId() == id)
                .findFirst();
    }
}

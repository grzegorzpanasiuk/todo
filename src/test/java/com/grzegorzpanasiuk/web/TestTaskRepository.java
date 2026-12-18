package com.grzegorzpanasiuk.web;

import com.grzegorzpanasiuk.core.InMemoryTaskRepository;
import com.grzegorzpanasiuk.core.Task;
import com.grzegorzpanasiuk.core.TaskRepository;

import java.util.List;
import java.util.Optional;

/**
 * Real in-memory repository for tests that can be reset between test methods with {@link #deleteAll()}.
 */
class TestTaskRepository implements TaskRepository {
    private TaskRepository delegate = InMemoryTaskRepository.empty();

    void deleteAll() {
        delegate = InMemoryTaskRepository.empty();
    }

    @Override
    public List<Task> findAll() {
        return delegate.findAll();
    }

    @Override
    public Task add(String description) {
        return delegate.add(description);
    }

    @Override
    public boolean deleteById(int id) {
        return delegate.deleteById(id);
    }

    @Override
    public Optional<Task> findById(int id) {
        return delegate.findById(id);
    }
}

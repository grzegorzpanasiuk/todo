package com.grzegorzpanasiuk.core;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    List<Task> findAll();

    Task add(String description);

    /**
     * Removes the task with the given id.
     * <p>
     * This repository holds no business rules, so {@code false} means only that
     * no task with this id exists. Rules that may forbid deleting a task must be
     * checked by the caller before calling this method.
     *
     * @param id the id of the task to remove
     * @return {@code true} if a task was removed, {@code false} if no task has this id
     */
    boolean deleteById(int id);

    Optional<Task> findById(int id);
}

package com.grzegorzpanasiuk.core;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.Random.class)
public class TaskTest {

    @Test
    public void isDone_newTask_returnsFalse() {
        Task newTask = new Task(1, "This is description");

        assertFalse(newTask.isDone());
    }

    @Test
    public void markAsDone_notDoneTask_makesTaskDone() {
        Task task = new Task(1, "This is another description");

        task.markAsDone();

        assertTrue(task.isDone());
    }

    @Test
    public void markAsDone_notDoneTask_returnsTrue() {
        Task task = new Task(1, "This is another description");

        boolean marked = task.markAsDone();

        assertTrue(marked);
    }

    @Test
    public void markAsDone_alreadyDoneTask_returnsFalse() {
        Task task = new Task(1, "This is description");
        task.markAsDone();

        boolean marked = task.markAsDone();

        assertFalse(marked);
    }

    @Test
    public void getCategory_newTask_returnsEmpty() {
        Task newTask = new Task(1, "This is description");

        assertEquals(Optional.empty(), newTask.getCategory());
    }

    @Test
    public void assignCategory_newTask_setsCategory() {
        Task newTask = new Task(1, "This is description");

        newTask.assignCategory(Category.WORK);

        assertEquals(Optional.of(Category.WORK), newTask.getCategory());
    }

    @Test
    public void assignCategory_taskWithCategory_replacesCategory() {
        Task task = new Task(1, "This is description");
        task.assignCategory(Category.WORK);

        task.assignCategory(Category.SHOPPING);

        assertEquals(Optional.of(Category.SHOPPING), task.getCategory());
    }

    @Test
    public void assignCategory_nullCategory_throwsNullPointerException() {
        Task task = new Task(1, "This is description");

        assertThrows(NullPointerException.class, () -> task.assignCategory(null));
    }

    @Test
    public void assignCategory_nullCategory_keepsCurrentCategory() {
        Task task = new Task(1, "This is description");
        task.assignCategory(Category.WORK);

        assertThrows(NullPointerException.class, () -> task.assignCategory(null));

        assertEquals(Optional.of(Category.WORK), task.getCategory());
    }

    @Test
    public void constructor_blankDescription_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Task(1, "  ")
        );
    }

    @Test
    public void constructor_tooShortDescription_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Task(1, "a".repeat(Task.MIN_DESCRIPTION_LENGTH - 1))
        );
    }

    @Test
    public void constructor_tooLongDescription_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Task(1, "a".repeat(Task.MAX_DESCRIPTION_LENGTH + 1))
        );
    }

    @Test
    public void isValidDescription_blankDescription_returnsFalse() {
        assertFalse(Task.isValidDescription("  "));
    }

    @Test
    public void isValidDescription_nonBlankDescription_returnsTrue() {
        assertTrue(Task.isValidDescription("Learn Java"));
    }

    @Test
    public void isValidDescription_tooLongDescription_returnsFalse() {
        assertFalse(Task.isValidDescription("a".repeat(Task.MAX_DESCRIPTION_LENGTH + 1)));
    }

    @Test
    public void isValidDescription_maxLengthDescription_returnsTrue() {
        assertTrue(Task.isValidDescription("a".repeat(Task.MAX_DESCRIPTION_LENGTH)));
    }

    @Test
    public void isValidDescription_tooShortDescription_returnsFalse() {
        assertFalse(Task.isValidDescription("a".repeat(Task.MIN_DESCRIPTION_LENGTH - 1)));
    }

    @Test
    public void isValidDescription_minLengthDescription_returnsTrue() {
        assertTrue(Task.isValidDescription("a".repeat(Task.MIN_DESCRIPTION_LENGTH)));
    }
}

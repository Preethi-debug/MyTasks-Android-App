
package com.example.mytasks;

import org.junit.Test;

import static org.junit.Assert.*;

public class TaskTest {

    @Test
    public void testTaskTitle() {
        Task task = new Task();
        task.setTitle("Complete Android Project");

        assertEquals("Complete Android Project", task.getTitle());
    }

    @Test
    public void testTaskId() {
        Task task = new Task();
        task.setId(101);

        assertEquals(101, task.getId());
    }

    @Test
    public void testTaskCompletion() {
        Task task = new Task();
        task.setCompleted(true);

        assertTrue(task.isCompleted());
    }

    @Test
    public void testTaskUserId() {
        Task task = new Task();
        task.setUserId(5);

        assertEquals(5, task.getUserId());
    }

    @Test
    public void testNewTaskDefaults() {
        Task task = new Task();

        assertEquals(0, task.getId());
        assertFalse(task.isCompleted());
        assertNull(task.getTitle());
    }
}

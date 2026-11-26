package kz.iitu.testingspringlab;

import kz.iitu.testingspringlab.entity.Task;
import kz.iitu.testingspringlab.repository.TaskRepository;
import kz.iitu.testingspringlab.service.TaskService;
import kz.iitu.testingspringlab.exception.TaskNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService(repository);
    }

    @Test
    @DisplayName("Successfully create a new task")
    void shouldCreateTask() {

        when(repository.save(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task task = invocation.getArgument(0);
                    task.setId(1L);
                    return task;
                });

        Task result = service.create("Learn JUnit");

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Learn JUnit", result.getTitle());
        assertFalse(result.isCompleted());
        assertNotNull(result.getCreatedAt());

        verify(repository).save(any(Task.class));
    }

    @Test
    @DisplayName("Find an existing task by ID")
    void shouldFindTaskById() {

        Task task = new Task("Learn Mockito");
        task.setId(1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(task));

        Task result = service.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Learn Mockito", result.getTitle());

        verify(repository).findById(1L);
    }

    @Test
    @DisplayName("Throw exception when task does not exist")
    void shouldThrowExceptionWhenTaskNotFound() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals(
                "Task not found with id: 99",
                exception.getMessage()
        );

        verify(repository).findById(99L);
    }

    @Test
    @DisplayName("Successfully update task completion status")
    void shouldUpdateCompletionStatus() {

        Task task = new Task("Complete laboratory work");
        task.setId(1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(task));

        when(repository.save(any(Task.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        Task result = service.updateCompleted(1L, true);

        assertNotNull(result);
        assertTrue(result.isCompleted());
        assertEquals(1L, result.getId());

        verify(repository).findById(1L);
        verify(repository).save(task);
    }

    @Test
    @DisplayName("Return all tasks")
    void shouldFindAllTasks() {

        Task first = new Task("First task");
        Task second = new Task("Second task");

        when(repository.findAll())
                .thenReturn(List.of(first, second));

        List<Task> result = service.findAll();

        assertEquals(2, result.size());
        assertEquals("First task", result.get(0).getTitle());

        verify(repository).findAll();
    }

    @Test
    @DisplayName("Successfully delete an existing task")
    void shouldDeleteTask() {

        Task task = new Task("Delete this task");
        task.setId(1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(task));

        service.delete(1L);

        verify(repository).findById(1L);
        verify(repository).delete(task);
    }

    @Test
    @DisplayName("Reject deletion of a nonexistent task")
    void shouldRejectDeletingMissingTask() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                TaskNotFoundException.class,
                () -> service.delete(99L)
        );

        verify(repository).findById(99L);
        verify(repository, never()).delete(any(Task.class));
    }
}
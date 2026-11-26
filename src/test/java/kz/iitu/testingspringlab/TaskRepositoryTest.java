package kz.iitu.testingspringlab;

import kz.iitu.testingspringlab.entity.Task;
import kz.iitu.testingspringlab.repository.TaskRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("Save and retrieve two tasks")
    void shouldSaveAndRetrieveTasks() {

        Task first = new Task("Learn JUnit");
        Task second = new Task("Learn Mockito");

        second.setCompleted(true);

        repository.saveAll(List.of(first, second));

        entityManager.flush();
        entityManager.clear();

        List<Task> tasks = repository.findAll();

        assertEquals(2, tasks.size());

        Task savedFirst = repository.findById(first.getId())
                .orElseThrow();

        Task savedSecond = repository.findById(second.getId())
                .orElseThrow();

        assertAll(
                () -> assertNotNull(savedFirst.getId()),
                () -> assertEquals("Learn JUnit",
                        savedFirst.getTitle()),
                () -> assertFalse(savedFirst.isCompleted()),
                () -> assertEquals("Learn Mockito",
                        savedSecond.getTitle()),
                () -> assertTrue(savedSecond.isCompleted())
        );
    }

    @Test
    @DisplayName("Find completed tasks")
    void shouldFindCompletedTasks() {

        Task first = new Task("Completed task");
        first.setCompleted(true);

        Task second = new Task("Pending task");

        repository.saveAll(List.of(first, second));

        entityManager.flush();
        entityManager.clear();

        List<Task> completedTasks =
                repository.findByCompleted(true);

        assertEquals(1, completedTasks.size());
        assertEquals("Completed task",
                completedTasks.getFirst().getTitle());
        assertTrue(completedTasks.getFirst().isCompleted());
    }

    @Test
    @DisplayName("Find incomplete tasks")
    void shouldFindIncompleteTasks() {

        Task first = new Task("Completed task");
        first.setCompleted(true);

        Task second = new Task("Pending task");

        repository.saveAll(List.of(first, second));

        entityManager.flush();
        entityManager.clear();

        List<Task> incompleteTasks =
                repository.findByCompleted(false);

        assertEquals(1, incompleteTasks.size());
        assertEquals("Pending task",
                incompleteTasks.getFirst().getTitle());
        assertFalse(incompleteTasks.getFirst().isCompleted());
    }

    @Test
    @DisplayName("Return empty result when no tasks exist")
    void shouldReturnEmptyList() {

        List<Task> tasks = repository.findByCompleted(true);

        assertTrue(tasks.isEmpty());
    }
}
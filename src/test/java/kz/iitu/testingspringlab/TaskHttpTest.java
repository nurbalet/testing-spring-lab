package kz.iitu.testingspringlab;

import kz.iitu.testingspringlab.dto.CreateTaskRequest;
import kz.iitu.testingspringlab.entity.Task;
import kz.iitu.testingspringlab.repository.TaskRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class TaskHttpTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private TaskRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("Create task using real HTTP request")
    void shouldCreateTaskOverHttp() {

        CreateTaskRequest request =
                new CreateTaskRequest("HTTP Testing");

        ResponseEntity<Task> response =
                restTemplate.postForEntity(
                        "/api/tasks",
                        request,
                        Task.class
                );

        assertEquals(
                HttpStatus.CREATED,
                response.getStatusCode()
        );

        Task task = response.getBody();

        assertNotNull(task);
        assertNotNull(task.getId());
        assertEquals("HTTP Testing", task.getTitle());
        assertFalse(task.isCompleted());
        assertNotNull(task.getCreatedAt());
        assertTrue(repository.existsById(task.getId()));
    }

    @Test
    @DisplayName("Retrieve task using real HTTP request")
    void shouldRetrieveTaskOverHttp() {

        Task saved = repository.save(
                new Task("Read task over HTTP")
        );

        ResponseEntity<Task> response =
                restTemplate.getForEntity(
                        "/api/tasks/" + saved.getId(),
                        Task.class
                );

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        Task task = response.getBody();

        assertNotNull(task);
        assertEquals(saved.getId(), task.getId());
        assertEquals(
                "Read task over HTTP",
                task.getTitle()
        );
        assertFalse(task.isCompleted());
    }
}
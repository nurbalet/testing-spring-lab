package kz.iitu.testingspringlab;

import kz.iitu.testingspringlab.entity.Task;
import kz.iitu.testingspringlab.service.TaskService;
import kz.iitu.testingspringlab.repository.TaskRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
class TaskIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TaskService service;

    @Autowired
    private TaskRepository repository;

    @Autowired
    private DataSource dataSource;

    @Test
    @DisplayName("PostgreSQL container is running")
    void shouldStartPostgreSQLContainer() {

        assertTrue(postgres.isRunning());

        System.out.println(
                "PostgreSQL container is running"
        );

        System.out.println(
                "JDBC URL: " + postgres.getJdbcUrl()
        );
    }

    @Test
    @DisplayName("Application uses real PostgreSQL database")
    void shouldUsePostgreSQLDatabase() throws Exception {

        try (Connection connection =
                     dataSource.getConnection()) {

            String databaseName = connection
                    .getMetaData()
                    .getDatabaseProductName();

            assertEquals("PostgreSQL", databaseName);

            assertEquals(
                    postgres.getJdbcUrl(),
                    connection.getMetaData().getURL()
            );

            System.out.println(
                    "Database product: " + databaseName
            );
        }
    }

    @Test
    @DisplayName("Create and retrieve task from PostgreSQL")
    void shouldCreateAndRetrieveTask() {

        Task created = service.create(
                "PostgreSQL integration test"
        );

        assertNotNull(created.getId());

        Task retrieved = service.findById(
                created.getId()
        );

        assertEquals(
                created.getId(),
                retrieved.getId()
        );

        assertEquals(
                "PostgreSQL integration test",
                retrieved.getTitle()
        );

        assertFalse(retrieved.isCompleted());
        assertNotNull(retrieved.getCreatedAt());
    }

    @Test
    @DisplayName("Persist completed status in PostgreSQL")
    void shouldPersistCompletedStatus() {

        Task created = service.create(
                "Complete PostgreSQL task"
        );

        service.updateCompleted(
                created.getId(), true
        );

        Task retrieved = repository
                .findById(created.getId())
                .orElseThrow();

        assertTrue(retrieved.isCompleted());
    }
}
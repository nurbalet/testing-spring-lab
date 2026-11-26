package kz.iitu.testingspringlab;

import kz.iitu.testingspringlab.entity.Task;
import kz.iitu.testingspringlab.repository.TaskRepository;
import kz.iitu.testingspringlab.service.TaskService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskPaginationTest {

    @Autowired
    private TaskService service;

    @Autowired
    private TaskRepository repository;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        repository.deleteAll();

        repository.saveAll(List.of(
                new Task("Alpha"),
                new Task("Beta"),
                new Task("Gamma"),
                new Task("Delta"),
                new Task("Epsilon")
        ));
    }

    @Test
    @DisplayName("Return the first page")
    void shouldReturnFirstPage() {

        Page<Task> result =
                service.findPage(0, 2, "id", "asc");

        assertEquals(2, result.getContent().size());
        assertEquals(5, result.getTotalElements());
        assertEquals(3, result.getTotalPages());
        assertTrue(result.isFirst());
    }

    @Test
    @DisplayName("Return the last page")
    void shouldReturnLastPage() {

        Page<Task> result =
                service.findPage(2, 2, "id", "asc");

        assertEquals(1, result.getContent().size());
        assertTrue(result.isLast());
        assertEquals(2, result.getNumber());
    }

    @Test
    @DisplayName("Return empty page outside boundaries")
    void shouldReturnEmptyPage() {

        Page<Task> result =
                service.findPage(10, 2, "id", "asc");

        assertTrue(result.isEmpty());
        assertEquals(5, result.getTotalElements());
    }

    @Test
    @DisplayName("Sort tasks by title ascending")
    void shouldSortAscending() {

        Page<Task> result =
                service.findPage(0, 10, "title", "asc");

        List<String> titles = result.getContent()
                .stream()
                .map(Task::getTitle)
                .toList();

        assertEquals(List.of(
                "Alpha", "Beta", "Delta",
                "Epsilon", "Gamma"
        ), titles);
    }

    @Test
    @DisplayName("Sort tasks by title descending")
    void shouldSortDescending() {

        Page<Task> result =
                service.findPage(0, 10, "title", "desc");

        List<String> titles = result.getContent()
                .stream()
                .map(Task::getTitle)
                .toList();

        assertEquals(List.of(
                "Gamma", "Epsilon", "Delta",
                "Beta", "Alpha"
        ), titles);
    }

    @Test
    @DisplayName("Reject negative page number")
    void shouldRejectNegativePage() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.findPage(-1, 10, "id", "asc")
        );
    }

    @Test
    @DisplayName("Reject zero page size")
    void shouldRejectZeroSize() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.findPage(0, 0, "id", "asc")
        );
    }

    @Test
    @DisplayName("Reject page size greater than 100")
    void shouldRejectLargeSize() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.findPage(0, 101, "id", "asc")
        );
    }

    @Test
    @DisplayName("Reject invalid sorting field")
    void shouldRejectInvalidSort() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.findPage(0, 10, "unknown", "asc")
        );
    }

    @Test
    @DisplayName("Reject invalid sorting direction")
    void shouldRejectInvalidDirection() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.findPage(0, 10, "id", "wrong")
        );
    }

    @Test
    @DisplayName("Return paginated tasks through REST API")
    void shouldReturnPaginatedApiResponse() throws Exception {

        mockMvc.perform(get("/api/tasks")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "title")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Alpha"))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    @DisplayName("Map invalid page exception to HTTP 400")
    void shouldReturnBadRequestForInvalidPage() throws Exception {

        mockMvc.perform(get("/api/tasks")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Page must not be negative"));
    }

    @Test
    @DisplayName("Return empty results when database is empty")
    void shouldReturnEmptyDatabaseResults() {

        repository.deleteAll();

        Page<Task> result =
                service.findPage(0, 10, "id", "asc");

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
    }
}
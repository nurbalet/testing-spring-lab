package kz.iitu.testingspringlab;

import kz.iitu.testingspringlab.controller.TaskController;
import kz.iitu.testingspringlab.entity.Task;
import kz.iitu.testingspringlab.exception.TaskNotFoundException;
import kz.iitu.testingspringlab.service.TaskService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService service;

    private Task task;

    @BeforeEach
    void setUp() {
        task = new Task("Learn Spring Testing");
        task.setId(1L);
    }

    @Test
    @DisplayName("GET /api/tasks returns all tasks")
    void shouldReturnAllTasks() throws Exception {

        when(service.findAll())
                .thenReturn(List.of(task));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title")
                        .value("Learn Spring Testing"))
                .andExpect(jsonPath("$[0].completed")
                        .value(false));

        verify(service).findAll();
    }

    @Test
    @DisplayName("GET /api/tasks/1 returns an existing task")
    void shouldReturnTaskById() throws Exception {

        when(service.findById(1L))
                .thenReturn(task);

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Learn Spring Testing"))
                .andExpect(jsonPath("$.completed")
                        .value(false));

        verify(service).findById(1L);
    }

    @Test
    @DisplayName("POST /api/tasks creates a new task")
    void shouldCreateTask() throws Exception {

        when(service.create("Learn Spring Testing"))
                .thenReturn(task);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Learn Spring Testing"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Learn Spring Testing"))
                .andExpect(jsonPath("$.completed")
                        .value(false));

        verify(service).create("Learn Spring Testing");
    }

    @Test
    @DisplayName("POST /api/tasks rejects an empty title")
    void shouldRejectInvalidTask() throws Exception {

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Title must not be empty"));

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("GET /api/tasks/99 returns 404")
    void shouldReturnNotFound() throws Exception {

        when(service.findById(99L))
                .thenThrow(new TaskNotFoundException(99L));

        mockMvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Task not found with id: 99"));

        verify(service).findById(99L);
    }
    @Test
    @DisplayName("PATCH updates task completion status")
    void shouldUpdateTask() throws Exception {

        task.setCompleted(true);

        when(service.updateCompleted(1L, true))
                .thenReturn(task);

        mockMvc.perform(patch("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"completed": true}
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.completed").value(true));

        verify(service).updateCompleted(1L, true);
    }

    @Test
    @DisplayName("DELETE removes an existing task")
    void shouldDeleteTask() throws Exception {

        mockMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    @DisplayName("DELETE returns 404 for a missing task")
    void shouldRejectDeletingMissingTask() throws Exception {

        doThrow(new TaskNotFoundException(99L))
                .when(service).delete(99L);

        mockMvc.perform(delete("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Task not found with id: 99"));

        verify(service).delete(99L);
    }

    @Test
    @DisplayName("PATCH rejects missing completion status")
    void shouldRejectInvalidUpdate() throws Exception {

        mockMvc.perform(patch("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Completed status is required"));

        verifyNoInteractions(service);
    }
    @GetMapping(params = "page")
    public Page<Task> findPage(
            @RequestParam int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String direction) {

        return service.findPage(
                page, size, sort, direction
        );
    }
}
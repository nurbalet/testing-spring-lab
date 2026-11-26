package kz.iitu.testingspringlab.controller;

import jakarta.validation.Valid;

import kz.iitu.testingspringlab.dto.CreateTaskRequest;
import kz.iitu.testingspringlab.dto.UpdateTaskRequest;
import kz.iitu.testingspringlab.entity.Task;
import kz.iitu.testingspringlab.service.TaskService;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Task> create(
            @Valid @RequestBody CreateTaskRequest request) {

        Task task = service.create(request.title());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(task);
    }

    @GetMapping
    public List<Task> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Task findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PatchMapping("/{id}")
    public Task updateCompleted(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request) {

        return service.updateCompleted(
                id,
                request.completed()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        service.delete(id);

        return ResponseEntity.noContent().build();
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
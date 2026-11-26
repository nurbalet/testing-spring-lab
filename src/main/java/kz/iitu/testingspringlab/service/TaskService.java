package kz.iitu.testingspringlab.service;

import kz.iitu.testingspringlab.entity.Task;
import kz.iitu.testingspringlab.exception.TaskNotFoundException;
import kz.iitu.testingspringlab.repository.TaskRepository;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task create(String title) {
        Task task = new Task(title);
        return repository.save(task);
    }

    public Task findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public List<Task> findAll() {
        return repository.findAll();
    }

    public Task updateCompleted(Long id, boolean completed) {
        Task task = findById(id);
        task.setCompleted(completed);
        return repository.save(task);
    }

    public void delete(Long id) {
        Task task = findById(id);
        repository.delete(task);
    }

    public Page<Task> findPage(
            int page,
            int size,
            String sort,
            String direction) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must not be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Size must be between 1 and 100");
        }

        if (!List.of("id", "title", "completed", "createdAt")
                .contains(sort)) {
            throw new IllegalArgumentException(
                    "Invalid sort field");
        }

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException(
                    "Invalid sort direction");
        }

        Sort sorting = Sort.by(
                Sort.Direction.fromString(direction),
                sort
        );

        return repository.findAll(
                PageRequest.of(page, size, sorting)
        );
    }
}
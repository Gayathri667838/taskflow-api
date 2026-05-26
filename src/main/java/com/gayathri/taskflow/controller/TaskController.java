package com.gayathri.taskflow.controller;

import com.gayathri.taskflow.model.Task;
import com.gayathri.taskflow.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

// Demonstrates: REST API design, proper HTTP status codes, clean endpoint structure
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // POST /api/tasks — Create a new task
    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody Task task) {
        Task created = taskService.createTask(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/tasks — Get all tasks (sorted by priority)
    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks() {
        return ResponseEntity.ok(taskService.getAllTasks());
    }

    // GET /api/tasks/{id} — Get task by ID
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    // PUT /api/tasks/{id} — Update a task fully
    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @Valid @RequestBody Task task) {
        return ResponseEntity.ok(taskService.updateTask(id, task));
    }

    // DELETE /api/tasks/{id} — Delete a task
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(Map.of("message", "Task " + id + " deleted successfully"));
    }

    // GET /api/tasks/filter?status=TODO — Filter by status
    @GetMapping("/filter")
    public ResponseEntity<List<Task>> filterTasks(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority) {

        if (status != null) return ResponseEntity.ok(taskService.getTasksByStatus(status));
        if (priority != null) return ResponseEntity.ok(taskService.getTasksByPriority(priority));
        return ResponseEntity.ok(taskService.getAllTasks());
    }

    // GET /api/tasks/summary — Stats summary using HashMap aggregation
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        return ResponseEntity.ok(taskService.getTaskSummary());
    }

    // POST /api/tasks/bulk-done — Bulk update using multithreading
    @PostMapping("/bulk-done")
    public ResponseEntity<Map<String, Object>> bulkMarkDone(@RequestBody List<Long> ids)
            throws InterruptedException, ExecutionException {
        return ResponseEntity.ok(taskService.bulkMarkDone(ids));
    }
}

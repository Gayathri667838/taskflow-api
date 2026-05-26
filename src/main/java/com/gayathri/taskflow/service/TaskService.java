package com.gayathri.taskflow.service;

import com.gayathri.taskflow.exception.TaskNotFoundException;
import com.gayathri.taskflow.model.Task;
import com.gayathri.taskflow.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

// Demonstrates: Collections Framework, Multithreading, OOP, Exception Handling
@Service
public class TaskService {

    private final TaskRepository taskRepository;

    // ConcurrentHashMap — thread-safe in-memory priority cache (demonstrates Multithreading awareness)
    private final ConcurrentHashMap<Long, Task.Priority> priorityCache = new ConcurrentHashMap<>();

    // ExecutorService for async task processing (demonstrates Multithreading)
    private final ExecutorService executorService = Executors.newFixedThreadPool(4);

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // CREATE
    @Transactional
    public Task createTask(Task task) {
        Task saved = taskRepository.save(task);
        priorityCache.put(saved.getId(), saved.getPriority());
        return saved;
    }

    // READ ALL — uses Collections: ArrayList, Comparator
    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>(taskRepository.findAll());
        // Sort by priority (HIGH first), then by createdAt desc — demonstrates Comparator chaining
        tasks.sort(Comparator
                .comparing(Task::getPriority).reversed()
                .thenComparing(Task::getCreatedAt, Comparator.reverseOrder()));
        return tasks;
    }

    // READ BY ID — demonstrates Exception Handling
    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    // UPDATE
    @Transactional
    public Task updateTask(Long id, Task updated) {
        Task existing = getTaskById(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setPriority(updated.getPriority());
        existing.setStatus(updated.getStatus());
        existing.setAssignedTo(updated.getAssignedTo());
        Task saved = taskRepository.save(existing);
        priorityCache.put(saved.getId(), saved.getPriority());
        return saved;
    }

    // DELETE
    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
        priorityCache.remove(id);
    }

    // FILTER by status
    public List<Task> getTasksByStatus(String status) {
        try {
            Task.Status s = Task.Status.valueOf(status.toUpperCase());
            return taskRepository.findByStatus(s);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status. Use: TODO, IN_PROGRESS, DONE");
        }
    }

    // FILTER by priority
    public List<Task> getTasksByPriority(String priority) {
        try {
            Task.Priority p = Task.Priority.valueOf(priority.toUpperCase());
            return taskRepository.findByPriority(p);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid priority. Use: LOW, MEDIUM, HIGH");
        }
    }

    // SUMMARY — demonstrates HashMap + Collections aggregation
    public Map<String, Object> getTaskSummary() {
        List<Task> all = taskRepository.findAll();

        // Group by status using HashMap
        Map<String, Long> byStatus = new HashMap<>();
        for (Task.Status s : Task.Status.values()) {
            byStatus.put(s.name(), all.stream().filter(t -> t.getStatus() == s).count());
        }

        // Group by priority using EnumMap (ordered, efficient)
        Map<String, Long> byPriority = new EnumMap<>(Task.Priority.class)
                .entrySet().stream()
                .collect(Collectors.toMap(e -> e.getKey().name(), Map.Entry::getValue));

        byPriority = new LinkedHashMap<>();
        for (Task.Priority p : Task.Priority.values()) {
            byPriority.put(p.name(), all.stream().filter(t -> t.getPriority() == p).count());
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalTasks", all.size());
        summary.put("byStatus", byStatus);
        summary.put("byPriority", byPriority);
        summary.put("cachedPriorities", priorityCache.size());
        return summary;
    }

    // ASYNC BULK OPERATION — demonstrates Multithreading with ExecutorService + Future
    public Map<String, Object> bulkMarkDone(List<Long> ids) throws InterruptedException, ExecutionException {
        List<Future<String>> futures = new ArrayList<>();

        for (Long id : ids) {
            Future<String> future = executorService.submit(() -> {
                try {
                    Task task = getTaskById(id);
                    task.setStatus(Task.Status.DONE);
                    taskRepository.save(task);
                    return "Task " + id + " marked DONE by thread: " + Thread.currentThread().getName();
                } catch (TaskNotFoundException ex) {
                    return "Task " + id + " not found — skipped";
                }
            });
            futures.add(future);
        }

        List<String> results = new ArrayList<>();
        for (Future<String> f : futures) {
            results.add(f.get()); // blocks until each thread finishes
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("processed", ids.size());
        response.put("results", results);
        return response;
    }
}

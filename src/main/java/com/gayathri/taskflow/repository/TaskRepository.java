package com.gayathri.taskflow.repository;

import com.gayathri.taskflow.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatus(Task.Status status);
    List<Task> findByPriority(Task.Priority priority);
    List<Task> findByAssignedTo(String assignedTo);
    List<Task> findByStatusAndPriority(Task.Status status, Task.Priority priority);
}

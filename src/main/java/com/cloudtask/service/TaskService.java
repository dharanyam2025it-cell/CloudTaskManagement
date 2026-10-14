package com.cloudtask.service;

import com.cloudtask.model.Task;
import com.cloudtask.model.TaskPriority;
import com.cloudtask.model.TaskStatus;
import com.cloudtask.model.User;
import com.cloudtask.repository.TaskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Page<Task> getTasksForUser(User user, TaskStatus status, String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        if ((status != null) || (keyword != null && !keyword.isBlank())) {
            String trimmedKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
            return taskRepository.searchTasks(user, status, trimmedKeyword, pageable);
        }
        return taskRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }

    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    @Transactional
    public Task createTask(String title, String description, TaskPriority priority, User user) {
        Task task = new Task(title, description, TaskStatus.PENDING, priority, user);
        return taskRepository.save(task);
    }

    @Transactional
    public Task updateTask(Long taskId, String title, String description, TaskStatus status, TaskPriority priority, User user) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + taskId));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new SecurityException("You do not have permission to modify this task.");
        }

        task.setTitle(title);
        task.setDescription(description);
        task.setStatus(status);
        task.setPriority(priority);
        return taskRepository.save(task);
    }

    @Transactional
    public Task updateTaskStatus(Long taskId, TaskStatus status, User user) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + taskId));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new SecurityException("You do not have permission to update this task.");
        }

        task.setStatus(status);
        return taskRepository.save(task);
    }

    @Transactional
    public void deleteTask(Long taskId, User user) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + taskId));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new SecurityException("You do not have permission to delete this task.");
        }

        taskRepository.delete(task);
    }

    public Map<String, Long> getTaskStatistics(User user) {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", taskRepository.countByUser(user));
        stats.put("pending", taskRepository.countByUserAndStatus(user, TaskStatus.PENDING));
        stats.put("inProgress", taskRepository.countByUserAndStatus(user, TaskStatus.IN_PROGRESS));
        stats.put("completed", taskRepository.countByUserAndStatus(user, TaskStatus.COMPLETED));
        return stats;
    }

    public Map<String, Long> getSystemWideStatistics() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", taskRepository.count());
        stats.put("pending", taskRepository.countByStatus(TaskStatus.PENDING));
        stats.put("inProgress", taskRepository.countByStatus(TaskStatus.IN_PROGRESS));
        stats.put("completed", taskRepository.countByStatus(TaskStatus.COMPLETED));
        return stats;
    }
}

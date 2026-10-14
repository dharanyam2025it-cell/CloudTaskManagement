package com.cloudtask.controller;

import com.cloudtask.model.Task;
import com.cloudtask.model.TaskPriority;
import com.cloudtask.model.TaskStatus;
import com.cloudtask.model.User;
import com.cloudtask.service.TaskService;
import com.cloudtask.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TaskApiController {

    private final TaskService taskService;
    private final UserService userService;

    @Value("${app.instance.id:App-Local}")
    private String instanceId;

    public TaskApiController(TaskService taskService, UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> resp = new HashMap<>();
        resp.put("status", "UP");
        resp.put("instanceId", instanceId);
        resp.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/tasks")
    public ResponseEntity<Map<String, Object>> getTasks(
            @RequestParam(defaultValue = "admin") String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        User user = userService.findByUsername(username).orElseGet(() ->
                userService.registerUser(username, "password123", "Performance Tester")
        );

        Page<Task> tasks = taskService.getTasksForUser(user, null, null, page, size);

        Map<String, Object> response = new HashMap<>();
        response.put("instanceId", instanceId);
        response.put("totalElements", tasks.getTotalElements());
        response.put("totalPages", tasks.getTotalPages());
        response.put("tasks", tasks.getContent());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/tasks")
    public ResponseEntity<Map<String, Object>> createTask(
            @RequestParam(defaultValue = "admin") String username,
            @RequestParam(defaultValue = "Automated Load Test Task") String title,
            @RequestParam(defaultValue = "High concurrency test payload") String description,
            @RequestParam(defaultValue = "MEDIUM") TaskPriority priority) {

        User user = userService.findByUsername(username).orElseGet(() ->
                userService.registerUser(username, "password123", "Performance Tester")
        );

        Task task = taskService.createTask(title, description, priority, user);

        Map<String, Object> response = new HashMap<>();
        response.put("instanceId", instanceId);
        response.put("taskId", task.getId());
        response.put("status", task.getStatus());
        return ResponseEntity.ok(response);
    }
}

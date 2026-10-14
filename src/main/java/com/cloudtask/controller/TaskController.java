package com.cloudtask.controller;

import com.cloudtask.model.Task;
import com.cloudtask.model.TaskPriority;
import com.cloudtask.model.TaskStatus;
import com.cloudtask.model.User;
import com.cloudtask.service.TaskService;
import com.cloudtask.util.AuthCookieUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class TaskController {

    private final TaskService taskService;
    private final AuthCookieUtil authCookieUtil;

    public TaskController(TaskService taskService, AuthCookieUtil authCookieUtil) {
        this.taskService = taskService;
        this.authCookieUtil = authCookieUtil;
    }

    @GetMapping("/")
    public String index(HttpServletRequest request) {
        if (authCookieUtil.getAuthenticatedUser(request).isPresent()) {
            return "redirect:/tasks";
        }
        return "redirect:/login";
    }

    @GetMapping("/tasks")
    public String listTasks(@RequestParam(required = false) TaskStatus status,
                            @RequestParam(required = false) String keyword,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "6") int size,
                            HttpServletRequest request,
                            Model model) {
        Optional<User> userOpt = authCookieUtil.getAuthenticatedUser(request);
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        User user = userOpt.get();

        Page<Task> taskPage = taskService.getTasksForUser(user, status, keyword, page, size);

        model.addAttribute("user", user);
        model.addAttribute("tasks", taskPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", taskPage.getTotalPages());
        model.addAttribute("totalTasks", taskPage.getTotalElements());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("keyword", keyword);
        model.addAttribute("stats", taskService.getTaskStatistics(user));
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("priorities", TaskPriority.values());

        return "tasks";
    }

    @GetMapping("/tasks/new")
    public String newTaskForm(HttpServletRequest request, Model model) {
        Optional<User> userOpt = authCookieUtil.getAuthenticatedUser(request);
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        model.addAttribute("user", userOpt.get());
        model.addAttribute("task", new Task());
        model.addAttribute("priorities", TaskPriority.values());
        return "task-form";
    }

    @PostMapping("/tasks/create")
    public String createTask(@RequestParam String title,
                             @RequestParam(required = false) String description,
                             @RequestParam TaskPriority priority,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        Optional<User> userOpt = authCookieUtil.getAuthenticatedUser(request);
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        try {
            taskService.createTask(title, description, priority, userOpt.get());
            redirectAttributes.addFlashAttribute("successMessage", "Task created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error creating task: " + e.getMessage());
        }
        return "redirect:/tasks";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editTaskForm(@PathVariable Long id, HttpServletRequest request, Model model, RedirectAttributes redirectAttributes) {
        Optional<User> userOpt = authCookieUtil.getAuthenticatedUser(request);
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        Optional<Task> taskOpt = taskService.getTaskById(id);
        if (taskOpt.isEmpty() || !taskOpt.get().getUser().getId().equals(userOpt.get().getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Task not found or access denied.");
            return "redirect:/tasks";
        }
        model.addAttribute("user", userOpt.get());
        model.addAttribute("task", taskOpt.get());
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("priorities", TaskPriority.values());
        return "task-edit";
    }

    @PostMapping("/tasks/{id}/update")
    public String updateTask(@PathVariable Long id,
                             @RequestParam String title,
                             @RequestParam(required = false) String description,
                             @RequestParam TaskStatus status,
                             @RequestParam TaskPriority priority,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        Optional<User> userOpt = authCookieUtil.getAuthenticatedUser(request);
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        try {
            taskService.updateTask(id, title, description, status, priority, userOpt.get());
            redirectAttributes.addFlashAttribute("successMessage", "Task updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating task: " + e.getMessage());
        }
        return "redirect:/tasks";
    }

    @PostMapping("/tasks/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam TaskStatus status,
                               HttpServletRequest request,
                               RedirectAttributes redirectAttributes) {
        Optional<User> userOpt = authCookieUtil.getAuthenticatedUser(request);
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        try {
            taskService.updateTaskStatus(id, status, userOpt.get());
            redirectAttributes.addFlashAttribute("successMessage", "Task status updated to " + status.getDisplayName() + "!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/tasks";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        Optional<User> userOpt = authCookieUtil.getAuthenticatedUser(request);
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        try {
            taskService.deleteTask(id, userOpt.get());
            redirectAttributes.addFlashAttribute("successMessage", "Task deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/tasks";
    }
}

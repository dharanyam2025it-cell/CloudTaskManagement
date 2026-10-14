package com.cloudtask.controller;

import com.cloudtask.model.User;
import com.cloudtask.service.TaskService;
import com.cloudtask.util.AuthCookieUtil;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import javax.sql.DataSource;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
public class DashboardController {

    private final TaskService taskService;
    private final AuthCookieUtil authCookieUtil;
    private final DataSource dataSource;

    @Value("${app.instance.id:App-Local}")
    private String instanceId;

    public DashboardController(TaskService taskService, AuthCookieUtil authCookieUtil, DataSource dataSource) {
        this.taskService = taskService;
        this.authCookieUtil = authCookieUtil;
        this.dataSource = dataSource;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpServletRequest request, Model model) {
        Optional<User> userOpt = authCookieUtil.getAuthenticatedUser(request);
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        User user = userOpt.get();

        // 1. Task Statistics
        model.addAttribute("user", user);
        model.addAttribute("userStats", taskService.getTaskStatistics(user));
        model.addAttribute("systemStats", taskService.getSystemWideStatistics());

        // 2. JVM & System Health Metrics
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        long heapUsedMB = memoryBean.getHeapMemoryUsage().getUsed() / (1024 * 1024);
        long heapMaxMB = memoryBean.getHeapMemoryUsage().getMax() / (1024 * 1024);
        int availableProcessors = Runtime.getRuntime().availableProcessors();

        Map<String, Object> systemMetrics = new HashMap<>();
        systemMetrics.put("instanceId", instanceId);
        systemMetrics.put("heapUsedMB", heapUsedMB);
        systemMetrics.put("heapMaxMB", heapMaxMB);
        systemMetrics.put("heapUsagePercent", (heapMaxMB > 0) ? (heapUsedMB * 100 / heapMaxMB) : 0);
        systemMetrics.put("availableProcessors", availableProcessors);
        systemMetrics.put("activeThreads", Thread.activeCount());

        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        systemMetrics.put("osName", osBean.getName() + " (" + osBean.getArch() + ")");

        model.addAttribute("systemMetrics", systemMetrics);

        // 3. HikariCP Connection Pool Scalability Metrics
        Map<String, Object> poolMetrics = new HashMap<>();
        if (dataSource instanceof HikariDataSource hikariDataSource) {
            HikariPoolMXBean poolMXBean = hikariDataSource.getHikariPoolMXBean();
            if (poolMXBean != null) {
                poolMetrics.put("activeConnections", poolMXBean.getActiveConnections());
                poolMetrics.put("idleConnections", poolMXBean.getIdleConnections());
                poolMetrics.put("totalConnections", poolMXBean.getTotalConnections());
                poolMetrics.put("threadsAwaitingConnection", poolMXBean.getThreadsAwaitingConnection());
                poolMetrics.put("maxPoolSize", hikariDataSource.getMaximumPoolSize());
                poolMetrics.put("poolName", hikariDataSource.getPoolName());
            }
        }
        model.addAttribute("poolMetrics", poolMetrics);

        return "dashboard";
    }
}

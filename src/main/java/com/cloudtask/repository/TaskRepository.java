package com.cloudtask.repository;

import com.cloudtask.model.Task;
import com.cloudtask.model.TaskStatus;
import com.cloudtask.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Demonstrates Database Scalability through Pagination
    Page<Task> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    // Filter by User and Status with Pagination
    Page<Task> findByUserAndStatusOrderByCreatedAtDesc(User user, TaskStatus status, Pageable pageable);

    // Filter by User, Status, and search query with Pagination
    @Query("SELECT t FROM Task t WHERE t.user = :user AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:keyword IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY t.createdAt DESC")
    Page<Task> searchTasks(@Param("user") User user,
                           @Param("status") TaskStatus status,
                           @Param("keyword") String keyword,
                           Pageable pageable);

    // Metric counts for the Dashboard
    long countByUser(User user);
    long countByUserAndStatus(User user, TaskStatus status);

    // System-wide metrics for Hackathon load testing
    long countByStatus(TaskStatus status);
}

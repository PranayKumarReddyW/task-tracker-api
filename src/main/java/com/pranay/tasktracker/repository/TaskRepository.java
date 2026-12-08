package com.pranay.tasktracker.repository;

import com.pranay.tasktracker.entity.Task;
import com.pranay.tasktracker.entity.TaskPriority;
import com.pranay.tasktracker.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    /**
     * Returns tasks filtered by status and/or priority (optional filters).
     * Sorted by priority: HIGH > MEDIUM > LOW, then newest first.
     */
    @Query("SELECT t FROM Task t " +
            "WHERE (:status IS NULL OR t.status = :status) " +
            "AND (:priority IS NULL OR t.priority = :priority) " +
            "ORDER BY CASE t.priority " +
            "WHEN com.pranay.tasktracker.entity.TaskPriority.HIGH THEN 1 " +
            "WHEN com.pranay.tasktracker.entity.TaskPriority.MEDIUM THEN 2 " +
            "WHEN com.pranay.tasktracker.entity.TaskPriority.LOW THEN 3 " +
            "END, t.createdAt DESC")
    List<Task> findByFilters(@Param("status") TaskStatus status,
                             @Param("priority") TaskPriority priority);
}

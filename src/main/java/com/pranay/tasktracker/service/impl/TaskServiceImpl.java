package com.pranay.tasktracker.service.impl;

import com.pranay.tasktracker.dto.TaskRequest;
import com.pranay.tasktracker.dto.TaskResponse;
import com.pranay.tasktracker.dto.TaskUpdateRequest;
import com.pranay.tasktracker.entity.Task;
import com.pranay.tasktracker.entity.TaskPriority;
import com.pranay.tasktracker.entity.TaskStatus;
import com.pranay.tasktracker.exception.ResourceNotFoundException;
import com.pranay.tasktracker.repository.TaskRepository;
import com.pranay.tasktracker.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    @Override
    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        log.info("Creating task. title='{}', priority={}, assignedTo={}",
                request.getTitle(), request.getPriority(), request.getAssignedTo());

        Task task = Task.builder()
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.OPEN)
                .priority(request.getPriority())
                .assignedTo(request.getAssignedTo())
                .build();

        Task saved = taskRepository.save(task);
        log.info("Task created successfully. id={}", saved.getId());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        log.debug("Fetching task by id={}", id);
        Task task = findTaskOrThrow(id);
        return toResponse(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasks(TaskStatus status, TaskPriority priority) {
        log.debug("Fetching tasks with filters. status={}, priority={}", status, priority);
        List<Task> tasks = taskRepository.findByFilters(status, priority);
        return tasks.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public TaskResponse updateTask(Long id, TaskUpdateRequest request) {
        log.info("Updating task. id={}, status={}, priority={}", id, request.getStatus(), request.getPriority());

        Task task = findTaskOrThrow(id);
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setAssignedTo(request.getAssignedTo());

        Task updated = taskRepository.save(task);
        log.info("Task updated successfully. id={}", updated.getId());
        return toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        log.info("Deleting task. id={}", id);
        Task task = findTaskOrThrow(id);
        taskRepository.delete(task);
        log.info("Task deleted successfully. id={}", id);
    }

    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }

    private TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .assignedTo(task.getAssignedTo())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}

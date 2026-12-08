package com.pranay.tasktracker.service;

import com.pranay.tasktracker.dto.TaskRequest;
import com.pranay.tasktracker.dto.TaskResponse;
import com.pranay.tasktracker.dto.TaskUpdateRequest;
import com.pranay.tasktracker.entity.TaskPriority;
import com.pranay.tasktracker.entity.TaskStatus;

import java.util.List;

public interface TaskService {

    TaskResponse createTask(TaskRequest request);

    TaskResponse getTaskById(Long id);

    List<TaskResponse> getTasks(TaskStatus status, TaskPriority priority);

    TaskResponse updateTask(Long id, TaskUpdateRequest request);

    void deleteTask(Long id);
}

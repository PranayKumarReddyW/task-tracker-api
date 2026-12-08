package com.pranay.tasktracker.service;

import com.pranay.tasktracker.dto.TaskRequest;
import com.pranay.tasktracker.dto.TaskResponse;
import com.pranay.tasktracker.dto.TaskUpdateRequest;
import com.pranay.tasktracker.entity.Task;
import com.pranay.tasktracker.entity.TaskPriority;
import com.pranay.tasktracker.entity.TaskStatus;
import com.pranay.tasktracker.exception.ResourceNotFoundException;
import com.pranay.tasktracker.repository.TaskRepository;
import com.pranay.tasktracker.service.impl.TaskServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    @Test
    void createTask_shouldDefaultStatusToOpen_whenStatusIsNull() {
        TaskRequest request = TaskRequest.builder()
                .title("Fix login bug")
                .description("Investigate login timeout")
                .status(null) // not provided
                .priority(TaskPriority.HIGH)
                .assignedTo("pranay")
                .build();

        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task t = invocation.getArgument(0);
            t.setId(1L);
            t.setCreatedAt(LocalDateTime.now());
            t.setUpdatedAt(LocalDateTime.now());
            return t;
        });

        TaskResponse response = taskService.createTask(request);

        assertEquals(1L, response.getId());
        assertEquals("Fix login bug", response.getTitle());
        assertEquals(TaskStatus.OPEN, response.getStatus()); // default applied
        assertEquals(TaskPriority.HIGH, response.getPriority());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void updateTask_shouldThrowNotFound_whenTaskDoesNotExist() {
        TaskUpdateRequest request = TaskUpdateRequest.builder()
                .title("Updated")
                .status(TaskStatus.IN_PROGRESS)
                .priority(TaskPriority.MEDIUM)
                .build();

        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> taskService.updateTask(99L, request));

        assertTrue(ex.getMessage().contains("99"));
        verify(taskRepository, never()).save(any(Task.class));
    }
}

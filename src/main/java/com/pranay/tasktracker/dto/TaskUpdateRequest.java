package com.pranay.tasktracker.dto;

import com.pranay.tasktracker.entity.TaskPriority;
import com.pranay.tasktracker.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskUpdateRequest {

    @NotBlank(message = "title is required")
    @Size(max = 200, message = "title must be at most 200 characters")
    private String title;

    @Size(max = 1000, message = "description must be at most 1000 characters")
    private String description;

    @NotNull(message = "status is required (OPEN, IN_PROGRESS, or DONE)")
    private TaskStatus status;

    @NotNull(message = "priority is required (HIGH, MEDIUM, or LOW)")
    private TaskPriority priority;

    @Size(max = 100, message = "assignedTo must be at most 100 characters")
    private String assignedTo;
}

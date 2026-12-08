package com.pranay.tasktracker.controller;

import com.pranay.tasktracker.dto.AttachmentResponse;
import com.pranay.tasktracker.dto.TaskRequest;
import com.pranay.tasktracker.dto.TaskResponse;
import com.pranay.tasktracker.dto.TaskUpdateRequest;
import com.pranay.tasktracker.entity.TaskPriority;
import com.pranay.tasktracker.entity.TaskStatus;
import com.pranay.tasktracker.service.AttachmentService;
import com.pranay.tasktracker.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Slf4j
public class TaskController {

    private final TaskService taskService;
    private final AttachmentService attachmentService;

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request) {
        log.info("API: Create task request received. title={}", request.getTitle());
        TaskResponse response = taskService.createTask(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get tasks with optional filters.
     * Examples:
     *  GET /api/tasks
     *  GET /api/tasks?status=OPEN&priority=HIGH
     */
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority) {
        log.info("API: Get tasks request received. status={}, priority={}", status, priority);
        return ResponseEntity.ok(taskService.getTasks(status, priority));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        log.info("API: Get task by id request received. id={}", id);
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id,
                                                   @Valid @RequestBody TaskUpdateRequest request) {
        log.info("API: Update task request received. id={}", id);
        return ResponseEntity.ok(taskService.updateTask(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        log.info("API: Delete task request received. id={}", id);
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Upload an attachment for a task.
     * Postman: Body -> form-data -> key="file" (type File)
     */
    @PostMapping(value = "/{id}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AttachmentResponse> uploadAttachment(@PathVariable Long id,
                                                              @RequestPart("file") MultipartFile file) {
        log.info("API: Upload attachment request received. taskId={}, fileName={}", id, file.getOriginalFilename());
        AttachmentResponse response = attachmentService.uploadAttachment(id, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/attachments")
    public ResponseEntity<List<AttachmentResponse>> getAttachments(@PathVariable Long id) {
        log.info("API: Get attachments request received. taskId={}", id);
        return ResponseEntity.ok(attachmentService.getAttachmentsByTaskId(id));
    }
}

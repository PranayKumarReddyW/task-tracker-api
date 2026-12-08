package com.pranay.tasktracker.service.impl;

import com.pranay.tasktracker.dto.AttachmentResponse;
import com.pranay.tasktracker.entity.Task;
import com.pranay.tasktracker.entity.TaskAttachment;
import com.pranay.tasktracker.exception.BadRequestException;
import com.pranay.tasktracker.exception.FileStorageException;
import com.pranay.tasktracker.exception.ResourceNotFoundException;
import com.pranay.tasktracker.repository.TaskAttachmentRepository;
import com.pranay.tasktracker.repository.TaskRepository;
import com.pranay.tasktracker.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttachmentServiceImpl implements AttachmentService {

    private static final long MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5 MB
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "pdf");
    private static final Map<String, String> EXTENSION_TO_CONTENT_TYPE = Map.of(
            "png", "image/png",
            "jpg", "image/jpeg",
            "pdf", "application/pdf"
    );

    private final S3Client s3Client;
    private final TaskRepository taskRepository;
    private final TaskAttachmentRepository attachmentRepository;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Override
    @Transactional
    public AttachmentResponse uploadAttachment(Long taskId, MultipartFile file) {
        log.info("Upload requested. taskId={}, originalFileName={}, size={}",
                taskId, file != null ? file.getOriginalFilename() : null, file != null ? file.getSize() : null);

        // 1. Ensure task exists
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        // 2. Validate file
        validateFile(file);

        String originalFileName = sanitizeFileName(file.getOriginalFilename());
        String extension = getFileExtension(originalFileName);
        String contentType = resolveContentType(extension, file.getContentType());

        // 3. Generate a unique S3 key
        String s3Key = "tasks/" + taskId + "/" + UUID.randomUUID() + "-" + originalFileName;

        // 4. Upload to S3
        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3Key)
                    .contentType(contentType)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));
            log.info("File uploaded to S3. bucket={}, key={}", bucketName, s3Key);
        } catch (IOException e) {
            log.error("Failed to read file bytes for upload. taskId={}", taskId, e);
            throw new FileStorageException("Could not read the uploaded file", e);
        } catch (S3Exception e) {
            log.error("S3 upload failed. bucket={}, key={}, awsError={}", bucketName, s3Key,
                    e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage(), e);
            throw new FileStorageException("Failed to upload file to S3", e);
        }

        // 5. Save metadata in MySQL
        TaskAttachment attachment = TaskAttachment.builder()
                .task(task)
                .fileName(originalFileName)
                .s3Key(s3Key)
                .fileType(contentType)
                .fileSize(file.getSize())
                .build();

        TaskAttachment saved = attachmentRepository.save(attachment);
        log.info("Attachment metadata saved. attachmentId={}, taskId={}, s3Key={}", saved.getId(), taskId, s3Key);

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttachmentResponse> getAttachmentsByTaskId(Long taskId) {
        log.debug("Fetching attachments for taskId={}", taskId);

        if (!taskRepository.existsById(taskId)) {
            throw new ResourceNotFoundException("Task not found with id: " + taskId);
        }

        return attachmentRepository.findByTaskIdOrderByUploadedAtDesc(taskId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required and must not be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("File size must not exceed 5 MB");
        }

        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || originalFileName.isBlank()) {
            throw new BadRequestException("File name is required");
        }

        String extension = getFileExtension(originalFileName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Only png, jpg, and pdf file types are allowed");
        }
    }

    private String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
            throw new BadRequestException("File must have a valid extension (png, jpg, pdf)");
        }
        return fileName.substring(dotIndex + 1).toLowerCase();
    }

    private String resolveContentType(String extension, String requestContentType) {
        // Prefer a known content type based on extension for safety/consistency.
        return EXTENSION_TO_CONTENT_TYPE.getOrDefault(extension, requestContentType);
    }

    private String sanitizeFileName(String fileName) {
        // Remove path separators and trim to avoid unsafe names.
        String cleaned = fileName.replace("\\", "/");
        cleaned = cleaned.substring(cleaned.lastIndexOf('/') + 1);
        return cleaned.trim();
    }

    private AttachmentResponse toResponse(TaskAttachment attachment) {
        return AttachmentResponse.builder()
                .id(attachment.getId())
                .taskId(attachment.getTask().getId())
                .fileName(attachment.getFileName())
                .s3Key(attachment.getS3Key())
                .fileType(attachment.getFileType())
                .fileSize(attachment.getFileSize())
                .uploadedAt(attachment.getUploadedAt())
                .build();
    }
}

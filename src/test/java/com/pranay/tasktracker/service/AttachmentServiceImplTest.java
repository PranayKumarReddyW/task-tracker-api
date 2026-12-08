package com.pranay.tasktracker.service;

import com.pranay.tasktracker.dto.AttachmentResponse;
import com.pranay.tasktracker.entity.Task;
import com.pranay.tasktracker.entity.TaskAttachment;
import com.pranay.tasktracker.entity.TaskPriority;
import com.pranay.tasktracker.entity.TaskStatus;
import com.pranay.tasktracker.exception.BadRequestException;
import com.pranay.tasktracker.repository.TaskAttachmentRepository;
import com.pranay.tasktracker.repository.TaskRepository;
import com.pranay.tasktracker.service.impl.AttachmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttachmentServiceImplTest {

    @Mock
    private S3Client s3Client;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskAttachmentRepository attachmentRepository;

    @InjectMocks
    private AttachmentServiceImpl attachmentService;

    private Task task;

    @BeforeEach
    void setUp() {
        task = Task.builder()
                .id(1L)
                .title("Fix login bug")
                .status(TaskStatus.OPEN)
                .priority(TaskPriority.HIGH)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        ReflectionTestUtils.setField(attachmentService, "bucketName", "test-bucket");
    }

    @Test
    void uploadAttachment_success_shouldUploadToS3AndSaveMetadata() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "screenshot.png", "image/png", "fake-image-content".getBytes());

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().build());
        when(attachmentRepository.save(any(TaskAttachment.class))).thenAnswer(invocation -> {
            TaskAttachment a = invocation.getArgument(0);
            a.setId(10L);
            a.setUploadedAt(LocalDateTime.now());
            return a;
        });

        AttachmentResponse response = attachmentService.uploadAttachment(1L, file);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(1L, response.getTaskId());
        assertEquals("screenshot.png", response.getFileName());
        assertTrue(response.getS3Key().startsWith("tasks/1/"));
        assertTrue(response.getS3Key().endsWith("-screenshot.png"));
        assertEquals("image/png", response.getFileType());

        verify(s3Client).putObject(any(PutObjectRequest.class), any(RequestBody.class));
        verify(attachmentRepository).save(any(TaskAttachment.class));
    }

    @Test
    void uploadAttachment_invalidFileType_shouldThrowBadRequest() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "notes.txt", "text/plain", "hello".getBytes());

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> attachmentService.uploadAttachment(1L, file));

        assertTrue(ex.getMessage().contains("png, jpg, and pdf"));
        verify(s3Client, never()).putObject(any(PutObjectRequest.class), any(RequestBody.class));
        verify(attachmentRepository, never()).save(any(TaskAttachment.class));
    }
}

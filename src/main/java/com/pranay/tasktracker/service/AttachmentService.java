package com.pranay.tasktracker.service;

import com.pranay.tasktracker.dto.AttachmentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AttachmentService {

    AttachmentResponse uploadAttachment(Long taskId, MultipartFile file);

    List<AttachmentResponse> getAttachmentsByTaskId(Long taskId);
}

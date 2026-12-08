package com.pranay.tasktracker.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttachmentResponse {
    private Long id;
    private Long taskId;
    private String fileName;
    private String s3Key;
    private String fileType;
    private Long fileSize;
    private LocalDateTime uploadedAt;
}

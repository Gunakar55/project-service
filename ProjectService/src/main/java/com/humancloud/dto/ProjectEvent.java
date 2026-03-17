package com.humancloud.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectEvent {
    private String eventType;
    private Long projectId;
    private Long userId;
    private Long triggeredBy;
    private String title;
    private String message;
    private LocalDateTime createdAt;
}
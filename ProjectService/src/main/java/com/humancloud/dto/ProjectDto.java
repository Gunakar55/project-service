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
public class ProjectDto {

    private Long id;
    private String name;
    private String description;
    private String status;
    private String client;
    private String budget;
    private Long userid;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
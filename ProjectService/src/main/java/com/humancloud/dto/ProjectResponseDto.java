package com.humancloud.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponseDto {
    private Long id;
    private String name;
    private String description;
    private String status;
    private String client;
    private String budget;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<UserDto> employees;
}
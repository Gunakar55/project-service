package com.humancloud.service;

import com.humancloud.dto.ProjectEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProjectEventProducer {

    private final KafkaTemplate<String, ProjectEvent> kafkaTemplate;

    public void sendEmployeeAssignedEvent(Long projectId, Long userId, Long triggeredBy, String projectName) {
        ProjectEvent event = ProjectEvent.builder()
                .eventType("EMPLOYEE_ASSIGNED_TO_PROJECT")
                .projectId(projectId)
                .userId(userId)
                .triggeredBy(triggeredBy)
                .title("Project Assignment")
                .message("You have been assigned to project " + projectName)
                .createdAt(LocalDateTime.now())
                .build();

        kafkaTemplate.send("project-events", String.valueOf(projectId), event);
    }

    public void sendEmployeeRemovedEvent(Long projectId, Long userId, Long triggeredBy, String projectName) {
        ProjectEvent event = ProjectEvent.builder()
                .eventType("EMPLOYEE_REMOVED_FROM_PROJECT")
                .projectId(projectId)
                .userId(userId)
                .triggeredBy(triggeredBy)
                .title("Project Unassignment")
                .message("You have been removed from project " + projectName)
                .createdAt(LocalDateTime.now())
                .build();

        kafkaTemplate.send("project-events", String.valueOf(projectId), event);
    }
}
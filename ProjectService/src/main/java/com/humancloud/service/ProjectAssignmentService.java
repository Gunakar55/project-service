package com.humancloud.service;

import com.humancloud.dto.ProjectResponseDto;
import com.humancloud.dto.UserDto;
import com.humancloud.entity.ProjectAssignment;
import com.humancloud.entity.Projects;
import com.humancloud.exception.BadRequestException;
import com.humancloud.exception.ResourceNotFoundException;
import com.humancloud.repository.ProjectAssignmentRepository;
import com.humancloud.repository.ProjectRepository;
import com.humancloud.repository.UserClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectAssignmentService {

    private final ProjectRepository projectRepository;
    private final ProjectAssignmentRepository assignmentRepository;
    private final UserClient userClient;
    private final ProjectEventProducer projectEventProducer;

    @Transactional
    public ProjectResponseDto assignSingleUser(Long projectId, Long userId) {
        Projects project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        if (userId == null) {
            throw new BadRequestException("User id cannot be null");
        }

        if (!assignmentRepository.existsByProjectIdAndUserId(projectId, userId)) {
            ProjectAssignment assignment = ProjectAssignment.builder()
                    .projectId(projectId)
                    .userId(userId)
                    .build();

            assignmentRepository.save(assignment);

            projectEventProducer.sendEmployeeAssignedEvent(
                    projectId,
                    userId,
                    1L, // replace later with logged-in admin/user id
                    project.getName()
            );
        }

        return buildProjectResponse(project);
    }

    @Transactional
    public ProjectResponseDto assignMultipleUsers(Long projectId, List<Long> userIds) {
        Projects project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        if (userIds == null || userIds.isEmpty()) {
            throw new BadRequestException("User ids cannot be empty");
        }

        for (Long userId : userIds) {
            if (userId == null) {
                continue;
            }

            if (!assignmentRepository.existsByProjectIdAndUserId(projectId, userId)) {
                ProjectAssignment assignment = ProjectAssignment.builder()
                        .projectId(projectId)
                        .userId(userId)
                        .build();

                assignmentRepository.save(assignment);

                projectEventProducer.sendEmployeeAssignedEvent(
                        projectId,
                        userId,
                        1L, // replace later with logged-in admin/user id
                        project.getName()
                );
            }
        }

        return buildProjectResponse(project);
    }

    @Transactional(readOnly = true)
    public List<UserDto> getAssignedUsers(Long projectId) {
        projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        List<ProjectAssignment> assignments = assignmentRepository.findByProjectId(projectId);
        List<Long> userIds = assignments.stream()
                .map(ProjectAssignment::getUserId)
                .toList();

        if (userIds.isEmpty()) {
            return Collections.emptyList();
        }

        return userClient.getUsersByIds(userIds);
    }

    @Transactional
    public void removeAssignedUser(Long projectId, Long userId) {
        Projects project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        if (!assignmentRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new ResourceNotFoundException("User is not assigned to this project");
        }

        assignmentRepository.deleteByProjectIdAndUserId(projectId, userId);

        projectEventProducer.sendEmployeeRemovedEvent(
                projectId,
                userId,
                1L,
                project.getName()
        );
    }

    @Transactional(readOnly = true)
    public ProjectResponseDto getProjectWithAssignedUsers(Long projectId) {
        Projects project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        return buildProjectResponse(project);
    }

    public ProjectResponseDto buildProjectResponse(Projects project) {
        List<ProjectAssignment> assignments = assignmentRepository.findByProjectId(project.getId());
        List<Long> userIds = assignments.stream()
                .map(ProjectAssignment::getUserId)
                .toList();

        List<UserDto> users = new ArrayList<>();
        if (!userIds.isEmpty()) {
            users = userClient.getUsersByIds(userIds);
        }

        return ProjectResponseDto.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus())
                .client(project.getClient())
                .budget(project.getBudget())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .employees(users)
                .build();
    }
}
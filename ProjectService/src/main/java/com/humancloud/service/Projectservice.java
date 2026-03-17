package com.humancloud.service;

import com.humancloud.dto.ProjectDto;
import com.humancloud.dto.ProjectResponseDto;
import com.humancloud.entity.ProjectAssignment;
import com.humancloud.entity.Projects;
import com.humancloud.exception.BadRequestException;
import com.humancloud.exception.ResourceNotFoundException;
import com.humancloud.repository.ProjectAssignmentRepository;
import com.humancloud.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class Projectservice {

    private final ProjectRepository projectRepository;
    private final ProjectAssignmentRepository projectAssignmentRepository;
    private final ProjectAssignmentService projectAssignmentService;

    @Transactional
    public ProjectResponseDto createProject(ProjectDto dto) {
        validateProject(dto);

        Projects project = mapToEntity(dto);

        if (project.getStatus() == null || project.getStatus().isBlank()) {
            project.setStatus("NEW");
        }

        Projects saved = projectRepository.save(project);
        return projectAssignmentService.buildProjectResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProjectResponseDto getProjectById(Long id) {
        Projects project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        return projectAssignmentService.buildProjectResponse(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(projectAssignmentService::buildProjectResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectDto> getProjectsByUserId(Long userId) {
        List<ProjectAssignment> assignments = projectAssignmentRepository.findByUserId(userId);

        System.out.println("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA");
        System.out.println(assignments);
        if (assignments.isEmpty()) {
            return List.of();
        }

        List<Long> projectIds = assignments.stream()
                .map(ProjectAssignment::getProjectId)
                .distinct()
                .toList();
        System.out.println("==============================================================================Service project");
        System.out.println(projectIds+" projects ids ");
        List<Projects> projects = projectRepository.findAllById(projectIds);
        System.out.println(projectIds+" Projects ids ");
        return projects.stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional
    public ProjectResponseDto updateProject(Long id, ProjectDto dto) {
        Projects existingProject = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        if (dto.getName() != null && !dto.getName().isBlank()) {
            existingProject.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            existingProject.setDescription(dto.getDescription());
        }
        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            existingProject.setStatus(dto.getStatus());
        }
        if (dto.getClient() != null) {
            existingProject.setClient(dto.getClient());
        }
        if (dto.getBudget() != null) {
            existingProject.setBudget(dto.getBudget());
        }

        Projects updated = projectRepository.save(existingProject);
        return projectAssignmentService.buildProjectResponse(updated);
    }

    @Transactional
    public void deleteProject(Long id) {
        Projects project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        projectAssignmentRepository.deleteByProjectId(id);
        projectRepository.delete(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponseDto> searchProjectsByName(String name) {
        if (name == null || name.isBlank()) {
            return getAllProjects();
        }

        return projectRepository.findByNameContainingIgnoreCase(name.trim())
                .stream()
                .map(projectAssignmentService::buildProjectResponse)
                .toList();
    }

    private void validateProject(ProjectDto dto) {
        if (dto == null) {
            throw new BadRequestException("Project data cannot be null");
        }
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new BadRequestException("Project name is required");
        }
    }

    private ProjectDto mapToDto(Projects project) {
        if (project == null) {
            return null;
        }

        return ProjectDto.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus())
                .client(project.getClient())
                .budget(project.getBudget())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }

    private Projects mapToEntity(ProjectDto dto) {
        if (dto == null) {
            return null;
        }

        return Projects.builder()
                .id(dto.getId())
                .name(dto.getName())
                .description(dto.getDescription())
                .status(dto.getStatus())
                .client(dto.getClient())
                .budget(dto.getBudget())
                .createdAt(dto.getCreatedAt())
                .updatedAt(dto.getUpdatedAt())
                .build();
    }
}
package com.humancloud.controller;

import com.humancloud.dto.*;
import com.humancloud.service.ProjectAssignmentService;
import com.humancloud.service.Projectservice;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final Projectservice projectservice;
    private final ProjectAssignmentService projectAssignmentService;

    @PostMapping
    public ResponseEntity<ProjectResponseDto> createProject(@RequestBody ProjectDto dto) {

        ProjectResponseDto response = projectservice.createProject(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponseDto>> getAllProjects(
            @RequestParam(value = "search", required = false) String search
    ) {
        System.out.println("PPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPP");
        if (search != null && !search.trim().isEmpty()) {
            return ResponseEntity.ok(projectservice.searchProjectsByName(search.trim()));
        }
        return ResponseEntity.ok(projectservice.getAllProjects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> getProjectById(@PathVariable Long id) {
        ProjectResponseDto dto= projectservice.getProjectById(id);
        System.out.println(dto+"PRPRPPRPPRPRPPRPPRPRPPPRPRPPRPPRPRPRPPRPRPRPR");
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> updateProject(
            @PathVariable Long id,
            @RequestBody ProjectDto dto
    ) {
        return ResponseEntity.ok(projectservice.updateProject(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteProject(@PathVariable Long id) {
        projectservice.deleteProject(id);
        return ResponseEntity.ok(new ApiResponse("Project deleted successfully"));
    }

    @PostMapping("/{projectId}/assign-user")
    public ResponseEntity<ProjectResponseDto> assignSingleUser(
            @PathVariable Long projectId,
            @RequestBody AssignSingleUserRequest request
    ) {
        return ResponseEntity.ok(
                projectAssignmentService.assignSingleUser(projectId, request.getUserId())
        );
    }

    @PostMapping("/{projectId}/assign-users")
    public ResponseEntity<ProjectResponseDto> assignMultipleUsers(
            @PathVariable Long projectId,
            @RequestBody AssignUsersRequest request
    ) {
        return ResponseEntity.ok(
                projectAssignmentService.assignMultipleUsers(projectId, request.getUserIds())
        );
    }

    @GetMapping("/{projectId}/users")
    public ResponseEntity<List<UserDto>> getAssignedUsers(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectAssignmentService.getAssignedUsers(projectId));
    }

    @DeleteMapping("/{projectId}/users/{userId}")
    public ResponseEntity<ApiResponse> removeAssignedUser(
            @PathVariable Long projectId,
            @PathVariable Long userId
    ) {
        projectAssignmentService.removeAssignedUser(projectId, userId);
        return ResponseEntity.ok(new ApiResponse("User removed from project successfully"));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ProjectDto>> getProjectsByUserId(@PathVariable Long userId) {
        System.out.println("USEREUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUUU");
        return ResponseEntity.ok(projectservice.getProjectsByUserId(userId));
    }
}
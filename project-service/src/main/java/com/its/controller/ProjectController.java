package com.its.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.its.dto.IssueDTO;
import com.its.dto.ProjectIssueResponseDTO;
import com.its.dto.ProjectRequestDTO;
import com.its.dto.ProjectResponseDTO;
import com.its.service.ProjectService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Exposes REST endpoints for managing projects and project-related issues. */
@RestController
@RequestMapping("/api/projects")
@Tag(name = "Project Service", description = "Endpoints for project management")
public class ProjectController {

	private final ProjectService projectService;

	public ProjectController(ProjectService projectService) {
		this.projectService = projectService;
	}

	/**
	 * Creates a new project and returns the created project details.
	 * 
	 * @param request
	 * @return
	 */
	@Operation(summary = "Create a new project")
	@PostMapping
	public ResponseEntity<ProjectResponseDTO> createProject(@Valid @RequestBody ProjectRequestDTO request) {
		return new ResponseEntity<>(projectService.createProject(request), HttpStatus.CREATED);
	}

	/**
	 * Retrieves all projects.
	 * 
	 * @return
	 */
	@Operation(summary = "Retrieve all projects")
	@GetMapping
	public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
		return ResponseEntity.ok(projectService.getAllProjects());
	}

	/**
	 * Retrieves a project by its unique identifier.
	 * 
	 * @param projectId
	 * @return
	 */
	@Operation(summary = "Retrieve a project by ID")
	@GetMapping("/{projectId}")
	public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Integer projectId) {
		return ResponseEntity.ok(projectService.getProjectById(projectId));
	}

	/**
	 * Updates an existing project using the supplied request data.
	 * 
	 * @param projectId
	 * @param request
	 * @return
	 */
	@Operation(summary = "Update a project by ID")
	@PutMapping("/{projectId}")
	public ResponseEntity<ProjectResponseDTO> updateProject(@PathVariable Integer projectId,
			@Valid @RequestBody ProjectRequestDTO request) {
		return ResponseEntity.ok(projectService.updateProject(projectId, request));
	}

	/**
	 * Deletes a project and returns a no-content response.
	 * 
	 * @param projectId
	 * @return
	 */
	@Operation(summary = "Delete a project by ID")
	@DeleteMapping("/{projectId}")
	public ResponseEntity<Void> deleteProject(@PathVariable Integer projectId) {
		projectService.deleteProject(projectId);
		return ResponseEntity.noContent().build();
	}

	/**
	 * Retrieves all projects owned by the specified user.
	 * 
	 * @param ownerId
	 * @return
	 */
	@Operation(summary = "Retrieve projects owned by a specific user")
	@GetMapping("/owner/{ownerId}")
	public ResponseEntity<List<ProjectResponseDTO>> getProjectsByOwner(@PathVariable Integer ownerId) {
		return ResponseEntity.ok(projectService.getProjectsByOwner(ownerId));
	}

	/**
	 * Retrieves issues associated with the specified project ID.
	 * 
	 * @param projectId
	 * @return
	 */
	@Operation(summary = "[STUB] Get issues within a project by ID (inter-service)")
	@GetMapping("/{projectId}/issues")
	public ResponseEntity<ProjectIssueResponseDTO> getIssuesByProjectId(@PathVariable Integer projectId) {
		return ResponseEntity.ok(projectService.getIssuesByProjectId(projectId));
	}

	/**
	 * Retrieves issues associated with the specified project name.
	 * 
	 * @param projectName
	 * @return
	 */
	@Operation(summary = "[STUB] Get issues within a project by name (inter-service)")
	@GetMapping("/projectName/{projectName}/issues")
	public ResponseEntity<ProjectIssueResponseDTO> getIssuesByProjectName(@PathVariable String projectName) {
		return ResponseEntity.ok(projectService.getIssuesByProjectName(projectName));
	}
}
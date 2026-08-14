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

import com.its.dto.AssigneeIssueResponseDTO;
import com.its.dto.IssueRequestDTO;
import com.its.dto.IssueResponseDTO;
import com.its.dto.OwnerIssueResponseDTO;
import com.its.dto.ProjectIssueResponseDTO;
import com.its.service.IssueService;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Exposes REST endpoints for creating, retrieving, updating, and deleting issues. */
@RestController
@RequestMapping("/api/issues")
@Tag(name = "Issue Service", description = "Endpoints for issue management")
public class IssueController {

	private final IssueService issueService;

	public IssueController(IssueService issueService) {
		this.issueService = issueService;
	}

	/**
	 * Creates a new issue and returns the created issue with HTTP status 201.
	 * @param request
	 * @return
	 */
	@Operation(summary = "Create a new issue")
	@PostMapping
	public ResponseEntity<IssueResponseDTO> createIssue(@Valid @RequestBody IssueRequestDTO request) {
		return new ResponseEntity<>(issueService.createIssue(request), HttpStatus.CREATED);
	}

	/**
	 * Retrieves all issues and returns them with HTTP status 200.
	 * @return
	 */
	@Operation(summary = "Retrieve all issues")
	@GetMapping
	public ResponseEntity<List<IssueResponseDTO>> getAllIssues() {
		return ResponseEntity.ok(issueService.getAllIssues());
	}

	/**
	 * Retrieves an issue by its identifier and returns it with HTTP status 200.
	 * @param id
	 * @return
	 */
	@Operation(summary = "Retrieve an issue by ID")
	@GetMapping("/{id}")
	public ResponseEntity<IssueResponseDTO> getIssueById(@PathVariable Integer id) {
		return ResponseEntity.ok(issueService.getIssueById(id));
	}

	/**
	 * Updates an existing issue by its identifier and returns the updated issue.
	 * @param id
	 * @param request
	 * @return
	 */
	@Operation(summary = "Update an issue by ID")
	@PutMapping("/{id}")
	public ResponseEntity<IssueResponseDTO> updateIssue(@PathVariable Integer id,
			@Valid @RequestBody IssueRequestDTO request) {
		return ResponseEntity.ok(issueService.updateIssue(id, request));
	}

	/**
	 * Retrieves all issues associated with a specific project.
	 * @param projectId
	 * @return
	 */
	@Operation(summary = "Retrieve issues within a specific project")
	@GetMapping("/project/{projectId}")
	public ResponseEntity<ProjectIssueResponseDTO> getIssuesByProject(@PathVariable Integer projectId) {
		return ResponseEntity.ok(issueService.getIssuesByProject(projectId));
	}

	/**
	 * Retrieves all issues created by a specific project owner.
	 * @param ownerId
	 * @return
	 */
	@Operation(summary = "Retrieve issues created by a specific owner")
	@GetMapping("/owner/{ownerId}")
	public ResponseEntity<OwnerIssueResponseDTO> getIssuesByOwner(@PathVariable Integer ownerId) {
		return ResponseEntity.ok(issueService.getIssuesByOwner(ownerId));
	}

	/**
	 * Retrieves all issues assigned to a specific user.
	 * @param assigneeId
	 * @return
	 */
	@Operation(summary = "Retrieve issues assigned to a specific assignee")
	@GetMapping("/assignee/{assigneeId}")
	public ResponseEntity<AssigneeIssueResponseDTO> getIssuesByAssignee(@PathVariable Integer assigneeId) {
		return ResponseEntity.ok(issueService.getIssuesByAssignee(assigneeId));
	}
	
	/**
	 * Deletes all issues belonging to a specific project and returns HTTP status 204.
	 * @param projectId
	 * @return
	 */
	@Hidden
	@Operation(summary = "Delete all issues belonging to a project (cascade from Project Service)")
	@DeleteMapping("/project/{projectId}")
	public ResponseEntity<Void> deleteIssuesByProject(@PathVariable Integer projectId) {
	    issueService.deleteIssuesByProject(projectId);
	    return ResponseEntity.noContent().build();   // 204, idempotent: 204 even if 0 deleted
	}
}
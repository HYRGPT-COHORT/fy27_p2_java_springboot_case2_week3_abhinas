package com.its.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.its.client.IssueFeign;
import com.its.dto.IssueDTO;
import com.its.dto.ProjectIssueResponseDTO;
import com.its.dto.ProjectRequestDTO;
import com.its.dto.ProjectResponseDTO;
import com.its.entity.Project;
import com.its.exception.ProjectNotFoundException;
import com.its.repository.ProjectRepository;
import com.its.service.ProjectService;

/** Implements business operations for managing projects and project issues. */
@Service
public class ProjectServiceImpl implements ProjectService {

	private final ProjectRepository projectRepository;
	private final IssueFeign issueFeign;

	public ProjectServiceImpl(ProjectRepository projectRepository, IssueFeign issueFeign) {
		this.projectRepository = projectRepository;
		this.issueFeign = issueFeign;
	}

	/**
	 * Creates and persists a new project from the supplied request.
	 */
	@Override
	public ProjectResponseDTO createProject(ProjectRequestDTO request) {
		Project project = new Project();
		project.setProjectName(request.getProjectName());
		project.setProjectOwner(request.getProjectOwner());
		project.setStartDate(request.getStartDate());
		project.setEndDate(request.getEndDate());
		return toResponse(projectRepository.save(project));
	}

	/**
	 * Retrieves all projects and converts them to response DTOs.
	 */
	@Override
	public List<ProjectResponseDTO> getAllProjects() {
		return projectRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
	}

	/**
	 * Retrieves a project by its unique identifier.
	 */
	@Override
	public ProjectResponseDTO getProjectById(Integer projectId) {
		return toResponse(findOrThrow(projectId));
	}

	/**
	 * Updates an existing project with the supplied request data.
	 */
	@Override
	public ProjectResponseDTO updateProject(Integer projectId, ProjectRequestDTO request) {
		Project project = findOrThrow(projectId);
		project.setProjectName(request.getProjectName());
		project.setProjectOwner(request.getProjectOwner());
		project.setStartDate(request.getStartDate());
		project.setEndDate(request.getEndDate());
		return toResponse(projectRepository.save(project));
	}

	/**
	 * Deletes a project and its associated issues from the system.
	 */
	@Override
	public void deleteProject(Integer projectId) {
		Project project = projectRepository.findById(projectId)
				.orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + projectId));

		issueFeign.deleteIssuesByProject(projectId);

		projectRepository.delete(project);
	}

	/**
	 * Retrieves all projects owned by the specified user.
	 */
	@Override
	public List<ProjectResponseDTO> getProjectsByOwner(Integer ownerId) {
		return projectRepository.findByProjectOwner(ownerId).stream().map(this::toResponse)
				.collect(Collectors.toList());
	}

	/**
	 * Finds a project by ID or throws an exception when it does not exist.
	 * 
	 * @param projectId
	 * @return
	 */
	private Project findOrThrow(Integer projectId) {
		return projectRepository.findById(projectId)
				.orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + projectId));
	}

	/**
	 * Converts a Project entity into a ProjectResponseDTO object.
	 * 
	 * @param p
	 * @return
	 */
	private ProjectResponseDTO toResponse(Project p) {
		return new ProjectResponseDTO(p.getId(), p.getProjectName(), p.getProjectOwner(), p.getStartDate(),
				p.getEndDate());
	}

	/**
	 * Retrieves all issues associated with the specified project ID.
	 */
	@Override
	public ProjectIssueResponseDTO getIssuesByProjectId(Integer projectId) {
		Project project = findOrThrow(projectId);
		ProjectIssueResponseDTO response = issueFeign.getIssuesByProject(projectId);
		response.setProject(new ProjectResponseDTO(project.getId(), project.getProjectName(), project.getProjectOwner(),
				project.getStartDate(), project.getEndDate()));
		return response;
	}

	/**
	 * Retrieves issues associated with a project identified by its name.
	 */
	@Override
	public ProjectIssueResponseDTO getIssuesByProjectName(String projectName) {
		List<Project> projects = projectRepository.findByProjectName(projectName);
		if (projects.isEmpty()) {
			throw new ProjectNotFoundException("Project not found with name: " + projectName);
		}
		Project project = projects.get(0);
		ProjectIssueResponseDTO response = issueFeign.getIssuesByProject(project.getId());
		response.setProject(new ProjectResponseDTO(project.getId(), project.getProjectName(), project.getProjectOwner(),
				project.getStartDate(), project.getEndDate()));
		return response;
	}
}

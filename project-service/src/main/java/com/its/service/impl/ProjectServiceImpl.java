package com.its.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.its.client.IssueFeign;
import com.its.dto.IssueDTO;
import com.its.dto.ProjectRequestDTO;
import com.its.dto.ProjectResponseDTO;
import com.its.entity.Project;
import com.its.exception.ProjectNotFoundException;
import com.its.repository.ProjectRepository;
import com.its.service.ProjectService;

@Service
public class ProjectServiceImpl implements ProjectService {

	private final ProjectRepository projectRepository;
	private final IssueFeign issueFeign;

	public ProjectServiceImpl(ProjectRepository projectRepository, IssueFeign issueFeign) {
        this.projectRepository = projectRepository;
        this.issueFeign=issueFeign;
    }

	@Override
	public ProjectResponseDTO createProject(ProjectRequestDTO request) {
		Project project = new Project();
		project.setProjectName(request.getProjectName());
		project.setProjectOwner(request.getProjectOwner());
		project.setStartDate(request.getStartDate());
		project.setEndDate(request.getEndDate());
		return toResponse(projectRepository.save(project));
	}

	@Override
	public List<ProjectResponseDTO> getAllProjects() {
		return projectRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
	}

	@Override
	public ProjectResponseDTO getProjectById(Integer projectId) {
		return toResponse(findOrThrow(projectId));
	}

	@Override
	public ProjectResponseDTO updateProject(Integer projectId, ProjectRequestDTO request) {
		Project project = findOrThrow(projectId);
		project.setProjectName(request.getProjectName());
		project.setProjectOwner(request.getProjectOwner());
		project.setStartDate(request.getStartDate());
		project.setEndDate(request.getEndDate());
		return toResponse(projectRepository.save(project));
	}

	@Override
	public void deleteProject(Integer projectId) {
	    Project project = projectRepository.findById(projectId)
	            .orElseThrow(() -> new ProjectNotFoundException(
	                    "Project not found with id: " + projectId));

	    issueFeign.deleteIssuesByProject(projectId);
	    
	    projectRepository.delete(project);
	}

	@Override
	public List<ProjectResponseDTO> getProjectsByOwner(Integer ownerId) {
		return projectRepository.findByProjectOwner(ownerId).stream().map(this::toResponse)
				.collect(Collectors.toList());
	}

	private Project findOrThrow(Integer projectId) {
		return projectRepository.findById(projectId)
				.orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + projectId));
	}

	private ProjectResponseDTO toResponse(Project p) {
		return new ProjectResponseDTO(p.getId(), p.getProjectName(), p.getProjectOwner(), p.getStartDate(),
				p.getEndDate());
	}

	@Override
	public List<IssueDTO> getIssuesByProjectId(Integer projectId) {
		findOrThrow(projectId);  
	    return issueFeign.getIssuesByProject(projectId);
	}

	@Override
	public List<IssueDTO> getIssuesByProjectName(String projectName) {
		List<Project> projects = projectRepository.findByProjectName(projectName);
	    if (projects.isEmpty()) {
	        throw new ProjectNotFoundException("Project not found with name: " + projectName);
	    }
	    Integer projectId = projects.get(0).getId(); 
	    return issueFeign.getIssuesByProject(projectId);
	}
}

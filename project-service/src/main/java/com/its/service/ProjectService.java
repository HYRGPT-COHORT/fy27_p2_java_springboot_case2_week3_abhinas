package com.its.service;

import java.util.List;

import com.its.dto.IssueDTO;
import com.its.dto.ProjectIssueResponseDTO;
import com.its.dto.ProjectRequestDTO;
import com.its.dto.ProjectResponseDTO;

/** Defines business operations for managing projects and their associated issues. */
public interface ProjectService {

	/** Creates a new project using the supplied request data. */
    ProjectResponseDTO createProject(ProjectRequestDTO request);

    /** Retrieves all available projects. */
    List<ProjectResponseDTO> getAllProjects();

    /** Retrieves a project using its unique identifier. */
    ProjectResponseDTO getProjectById(Integer projectId);

    /** Updates an existing project using the supplied request data. */
    ProjectResponseDTO updateProject(Integer projectId, ProjectRequestDTO request);

    /** Deletes a project using its unique identifier. */
    void deleteProject(Integer projectId);

    /** Retrieves all projects owned by the specified user. */
    List<ProjectResponseDTO> getProjectsByOwner(Integer ownerId);

    /** Retrieves all issues associated with the specified project ID. */
    ProjectIssueResponseDTO getIssuesByProjectId(Integer projectId);

    /** Retrieves all issues associated with the specified project name. */
    ProjectIssueResponseDTO getIssuesByProjectName(String projectName);
}

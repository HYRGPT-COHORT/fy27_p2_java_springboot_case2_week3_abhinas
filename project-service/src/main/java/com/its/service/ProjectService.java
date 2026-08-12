package com.its.service;

import java.util.List;

import com.its.dto.IssueDTO;
import com.its.dto.ProjectRequestDTO;
import com.its.dto.ProjectResponseDTO;

public interface ProjectService {

	public ProjectResponseDTO createProject(ProjectRequestDTO request);

    public List<ProjectResponseDTO> getAllProjects();

    public ProjectResponseDTO getProjectById(Integer projectId);

    public ProjectResponseDTO updateProject(Integer projectId, ProjectRequestDTO request);

    public void deleteProject(Integer projectId);

    public List<ProjectResponseDTO> getProjectsByOwner(Integer ownerId);
    
    public List<IssueDTO> getIssuesByProjectId(Integer projectId);
    
    public List<IssueDTO> getIssuesByProjectName(String projectName);
}

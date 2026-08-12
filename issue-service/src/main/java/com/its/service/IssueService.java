package com.its.service;

import java.util.List;

import com.its.dto.AssigneeIssueResponseDTO;
import com.its.dto.IssueRequestDTO;
import com.its.dto.IssueResponseDTO;
import com.its.dto.OwnerIssueResponseDTO;
import com.its.dto.ProjectIssueResponseDTO;

public interface IssueService {

	public IssueResponseDTO createIssue(IssueRequestDTO request);

	public List<IssueResponseDTO> getAllIssues();

	public IssueResponseDTO getIssueById(Integer id);

	public IssueResponseDTO updateIssue(Integer id, IssueRequestDTO request);

	public ProjectIssueResponseDTO getIssuesByProject(Integer projectId);

	public OwnerIssueResponseDTO getIssuesByOwner(Integer ownerId);

	public AssigneeIssueResponseDTO getIssuesByAssignee(Integer assigneeId);
	
	public int deleteIssuesByProject(Integer projectId);

}

package com.its.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.its.client.ProjectFeign;
import com.its.client.UserFeign;
import com.its.dto.AssigneeIssueResponseDTO;
import com.its.dto.IssueRequestDTO;
import com.its.dto.IssueResponseDTO;
import com.its.dto.OwnerIssueResponseDTO;
import com.its.dto.ProjectDTO;
import com.its.dto.ProjectIssueResponseDTO;
import com.its.dto.UserDTO;
import com.its.entity.Issue;
import com.its.exception.IssueNotFoundException;
import com.its.repository.IssueRepository;
import com.its.service.IssueService;

/** Implements issue-management operations and coordinates persistence with related microservices. */
@Service
public class IssueServiceImpl implements IssueService{

	private final IssueRepository issueRepository;
	private final ProjectFeign projectFeign;
	private final UserFeign userFeign;

	public IssueServiceImpl(IssueRepository issueRepository, ProjectFeign projectFeign, UserFeign userFeign) {
		this.issueRepository = issueRepository;
		this.projectFeign = projectFeign;
		this.userFeign = userFeign;
	}

	/** Creates and persists a new issue from the supplied request. */
	@Override
	public IssueResponseDTO createIssue(IssueRequestDTO request) {
		Issue issue = new Issue();
		applyRequest(issue, request);
		issue.setCreatedOn(LocalDate.now()); 
		issue.setLastUpdated(LocalDate.now());
		return toResponse(issueRepository.save(issue));
	}

	/** Retrieves all issues and converts them into response DTOs. */
	@Override
	public List<IssueResponseDTO> getAllIssues() {
		return issueRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
	}

	/** Retrieves an issue by ID or throws an exception when it does not exist. */
	@Override
	public IssueResponseDTO getIssueById(Integer id) {
		return toResponse(findOrThrow(id));
	}

	/** Updates an existing issue and refreshes its last-updated date. */
	@Override
	public IssueResponseDTO updateIssue(Integer id, IssueRequestDTO request) {
		Issue issue = findOrThrow(id);
		applyRequest(issue, request);
		issue.setLastUpdated(LocalDate.now()); 
		return toResponse(issueRepository.save(issue));
	}

	/** Retrieves project issues together with project details and the issue count. */
	@Override
	public ProjectIssueResponseDTO getIssuesByProject(Integer projectId) {
	    List<IssueResponseDTO> issues = mapList(issueRepository.findByProject(projectId));
	    ProjectDTO project = getProject(projectId);
	    return new ProjectIssueResponseDTO(project, issues.size(), issues);
	}

	/** Retrieves issues created by an owner together with owner details and the issue count. */
	@Override
	public OwnerIssueResponseDTO getIssuesByOwner(Integer ownerId) {
	    List<IssueResponseDTO> issues = mapList(issueRepository.findByCreatedBy(ownerId));
	    UserDTO owner = getUser(ownerId);
	    return new OwnerIssueResponseDTO(owner, issues.size(), issues);
	}

	/** Retrieves issues assigned to a user together with assignee details and the issue count. */
	@Override
	public AssigneeIssueResponseDTO getIssuesByAssignee(Integer assigneeId) {
	    List<IssueResponseDTO> issues = mapList(issueRepository.findByAssignee(assigneeId));
	    UserDTO assignee = getUser(assigneeId);
	    return new AssigneeIssueResponseDTO(assignee, issues.size(), issues);
	}
	
	/** Deletes all issues associated with a project and returns the number deleted. */
	@Override
	public int deleteIssuesByProject(Integer projectId) {
	    return issueRepository.deleteByProject(projectId);
	}
	
	/** Retrieves project details through the project service and returns null if the call fails. */
	private ProjectDTO getProject(Integer projectId) {
	    try {
	        return projectFeign.getProjectById(projectId);
	    } catch (Exception ex) {
	        return null;  
	    }
	}

	/** Retrieves user details through the user service and returns null if the call fails. */
	private UserDTO getUser(Integer userId) {
	    try {
	        return userFeign.getUserById(userId);
	    } catch (Exception ex) {
	        return null; 
	    }
	}
	
	/** Finds an issue by ID or throws IssueNotFoundException when absent. */
	private Issue findOrThrow(Integer id) {
		return issueRepository.findById(id)
				.orElseThrow(() -> new IssueNotFoundException("Issue not found with id: " + id));
	}

	/** Copies request values into the specified issue entity. */
	private void applyRequest(Issue issue, IssueRequestDTO r) {
		issue.setSummary(r.getSummary());
		issue.setDescription(r.getDescription());
		issue.setProject(r.getProject());
		issue.setAssignee(r.getAssignee());
		issue.setCreatedBy(r.getCreatedBy());
		issue.setPriority(r.getPriority());
		issue.setStatus(r.getStatus());
		issue.setType(r.getType());
		issue.setSprint(r.getSprint());
		issue.setStoryPoint(r.getStoryPoint());
		issue.setTags(r.getTags());
	}

	/** Converts a list of issue entities into response DTOs. */
	private List<IssueResponseDTO> mapList(List<Issue> issues) {
		return issues.stream().map(this::toResponse).collect(Collectors.toList());
	}

	/** Converts an issue entity into an IssueResponseDTO. */
	private IssueResponseDTO toResponse(Issue i) {
		return new IssueResponseDTO(i.getId(), i.getSummary(), i.getDescription(), i.getProject(), i.getAssignee(),
				i.getCreatedBy(), i.getPriority(), i.getStatus(), i.getType(), i.getCreatedOn(), i.getLastUpdated(),
				i.getSprint(), i.getStoryPoint(), i.getTags());
	}
}

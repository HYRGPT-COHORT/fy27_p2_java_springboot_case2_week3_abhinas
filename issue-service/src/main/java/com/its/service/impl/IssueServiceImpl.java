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

	@Override
	public IssueResponseDTO createIssue(IssueRequestDTO request) {
		Issue issue = new Issue();
		applyRequest(issue, request);
		issue.setCreatedOn(LocalDate.now()); 
		issue.setLastUpdated(LocalDate.now());
		return toResponse(issueRepository.save(issue));
	}

	@Override
	public List<IssueResponseDTO> getAllIssues() {
		return issueRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
	}

	@Override
	public IssueResponseDTO getIssueById(Integer id) {
		return toResponse(findOrThrow(id));
	}

	@Override
	public IssueResponseDTO updateIssue(Integer id, IssueRequestDTO request) {
		Issue issue = findOrThrow(id);
		applyRequest(issue, request);
		issue.setLastUpdated(LocalDate.now()); 
		return toResponse(issueRepository.save(issue));
	}

	@Override
	public ProjectIssueResponseDTO getIssuesByProject(Integer projectId) {
	    List<IssueResponseDTO> issues = mapList(issueRepository.findByProject(projectId));
	    ProjectDTO project = getProject(projectId);
	    return new ProjectIssueResponseDTO(project, issues.size(), issues);
	}

	@Override
	public OwnerIssueResponseDTO getIssuesByOwner(Integer ownerId) {
	    List<IssueResponseDTO> issues = mapList(issueRepository.findByCreatedBy(ownerId));
	    UserDTO owner = getUser(ownerId);
	    return new OwnerIssueResponseDTO(owner, issues.size(), issues);
	}

	@Override
	public AssigneeIssueResponseDTO getIssuesByAssignee(Integer assigneeId) {
	    List<IssueResponseDTO> issues = mapList(issueRepository.findByAssignee(assigneeId));
	    UserDTO assignee = getUser(assigneeId);
	    return new AssigneeIssueResponseDTO(assignee, issues.size(), issues);
	}
	
	@Override
	public int deleteIssuesByProject(Integer projectId) {
	    return issueRepository.deleteByProject(projectId);
	}
	
	private ProjectDTO getProject(Integer projectId) {
	    try {
	        return projectFeign.getProjectById(projectId);
	    } catch (Exception ex) {
	        return null;  
	    }
	}

	private UserDTO getUser(Integer userId) {
	    try {
	        return userFeign.getUserById(userId);
	    } catch (Exception ex) {
	        return null; 
	    }
	}
	
	private Issue findOrThrow(Integer id) {
		return issueRepository.findById(id)
				.orElseThrow(() -> new IssueNotFoundException("Issue not found with id: " + id));
	}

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

	private List<IssueResponseDTO> mapList(List<Issue> issues) {
		return issues.stream().map(this::toResponse).collect(Collectors.toList());
	}

	private IssueResponseDTO toResponse(Issue i) {
		return new IssueResponseDTO(i.getId(), i.getSummary(), i.getDescription(), i.getProject(), i.getAssignee(),
				i.getCreatedBy(), i.getPriority(), i.getStatus(), i.getType(), i.getCreatedOn(), i.getLastUpdated(),
				i.getSprint(), i.getStoryPoint(), i.getTags());
	}
}

package com.its.service;

import java.util.List;

import com.its.dto.AssigneeIssueResponseDTO;
import com.its.dto.IssueRequestDTO;
import com.its.dto.IssueResponseDTO;
import com.its.dto.OwnerIssueResponseDTO;
import com.its.dto.ProjectIssueResponseDTO;

/** Defines business operations for creating, retrieving, updating, and deleting issues. */
public interface IssueService {

	/** Creates and persists a new issue from the supplied request. */
    IssueResponseDTO createIssue(IssueRequestDTO request);

    /** Retrieves all issues as response DTOs. */
    List<IssueResponseDTO> getAllIssues();

    /** Retrieves an issue by ID. */
    IssueResponseDTO getIssueById(Integer id);

    /** Updates an existing issue with the supplied request data. */
    IssueResponseDTO updateIssue(Integer id, IssueRequestDTO request);

    /** Retrieves issues belonging to a project with project information. */
    ProjectIssueResponseDTO getIssuesByProject(Integer projectId);

    /** Retrieves issues created by an owner with owner information. */
    OwnerIssueResponseDTO getIssuesByOwner(Integer ownerId);

    /** Retrieves issues assigned to a user with assignee information. */
    AssigneeIssueResponseDTO getIssuesByAssignee(Integer assigneeId);

    /** Deletes all issues associated with a project and returns the deletion count. */
    int deleteIssuesByProject(Integer projectId);

}

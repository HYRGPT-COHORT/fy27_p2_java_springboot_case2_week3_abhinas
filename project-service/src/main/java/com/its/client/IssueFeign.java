package com.its.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.its.dto.IssueDTO;
import com.its.dto.ProjectIssueResponseDTO;

/** Defines a Feign client for communicating with the issue service. */
@FeignClient(name = "issue-service")
public interface IssueFeign {

	/** Retrieves all issues associated with the specified project. */
	@GetMapping("/api/issues/project/{projectId}")
	ProjectIssueResponseDTO getIssuesByProject(@PathVariable Integer projectId);
	
	/** Deletes all issues associated with the specified project. */
	@DeleteMapping("/api/issues/project/{projectId}")
    void deleteIssuesByProject(@PathVariable Integer projectId);
}

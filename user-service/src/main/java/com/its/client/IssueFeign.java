package com.its.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.its.dto.AssigneeIssueResponseDTO;
import com.its.dto.IssueDTO;

/** Declares a declarative client for communicating with the issue service. */
@FeignClient(name = "issue-service")
public interface IssueFeign {

	/** Retrieves issues assigned to the specified user ID. */
	@GetMapping("/api/issues/assignee/{assigneeId}")
	AssigneeIssueResponseDTO getIssuesByAssignee(@PathVariable Integer assigneeId);
}

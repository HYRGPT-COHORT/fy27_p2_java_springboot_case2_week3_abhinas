package com.its.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.its.dto.IssueDTO;

@FeignClient(name = "issue-service")
public interface IssueFeign {

	@GetMapping("/api/issues/assignee/{assigneeId}")
	List<IssueDTO> getIssuesByAssignee(@PathVariable Integer assigneeId);
}

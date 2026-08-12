package com.its.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.its.dto.ProjectDTO;

@FeignClient(name = "project-service")
public interface ProjectFeign {

	@GetMapping("/api/projects/{projectId}")
	ProjectDTO getProjectById(@PathVariable Integer projectId);
}

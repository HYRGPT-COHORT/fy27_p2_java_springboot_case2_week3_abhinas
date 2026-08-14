package com.its.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.its.dto.ProjectDTO;

/** Declares a Feign client for retrieving project data from the Project Service. */
@FeignClient(name = "project-service")
public interface ProjectFeign {

	/** Retrieves a project using its unique project identifier. */
	@GetMapping("/api/projects/{projectId}")
	ProjectDTO getProjectById(@PathVariable Integer projectId);
}

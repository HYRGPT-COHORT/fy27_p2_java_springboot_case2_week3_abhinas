package com.its.dto;

import com.its.enums.IssueType;
import com.its.enums.Priority;
import com.its.enums.Status;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IssueRequestDTO {

	@NotBlank(message = "Summary is required")
	private String summary;

	private String description;

	@NotNull(message = "Project ID is required")
	private Integer project;

	private Integer assignee;

	@NotNull(message = "Created-by (owner) ID is required")
	private Integer createdBy;

	@NotNull(message = "Priority is required (LOW, MEDIUM, HIGH, CRITICAL)")
	private Priority priority;

	@NotNull(message = "Status is required (OPEN, IN_PROGRESS, RESOLVED, CLOSED)")
	private Status status;

	@NotNull(message = "Type is required (BUG, TASK, STORY, EPIC)")
	private IssueType type;

	private String sprint;
	private Integer storyPoint;
	private String tags;
}

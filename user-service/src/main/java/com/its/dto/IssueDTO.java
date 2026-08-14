package com.its.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class IssueDTO {

	private Integer id;
	private String summary;
	private String description;
	private Integer project;
	private Integer assignee;
	private Integer createdBy;
	private String priority;
	private String status;
	private String type;
	private LocalDate createdOn;
	private LocalDate lastUpdated;
	private String sprint;
	private Integer storyPoint;
	private String tags;
}

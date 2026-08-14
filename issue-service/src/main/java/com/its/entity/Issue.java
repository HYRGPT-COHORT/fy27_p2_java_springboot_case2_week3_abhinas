package com.its.entity;

import java.time.LocalDate;

import com.its.enums.IssueType;
import com.its.enums.Priority;
import com.its.enums.Status;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Represents an issue persisted in the issue-service database. */
@Entity
@Table(name = "issue")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Issue {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false)
	private String summary;

	private String description;

	@Column(name = "project", nullable = false)
	private Integer project;

	@Column(name = "assignee")
	private Integer assignee; 

	@Column(name = "created_by")
	private Integer createdBy; 

	@Enumerated(EnumType.STRING)
	@Column(name = "priority")
	private Priority priority;

	@Enumerated(EnumType.STRING)
	@Column(name = "status")
	private Status status;

	@Enumerated(EnumType.STRING)
	@Column(name = "type")
	private IssueType type;

	@Column(name = "created_on")
	private LocalDate createdOn;

	@Column(name = "last_updated")
	private LocalDate lastUpdated;

	private String sprint;

	@Column(name = "story_point")
	private Integer storyPoint;

	private String tags;
}
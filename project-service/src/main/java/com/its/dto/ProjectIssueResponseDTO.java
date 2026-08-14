package com.its.dto;

import java.util.List;

import lombok.Data;

@Data
public class ProjectIssueResponseDTO {

	private ProjectResponseDTO project;      
    private int issueCount;
    private List<IssueDTO> issues;
}

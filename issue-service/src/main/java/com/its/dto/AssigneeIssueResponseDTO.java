package com.its.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AssigneeIssueResponseDTO {

	private UserDTO assignee;
    private int issueCount;
    private List<IssueResponseDTO> issues;
}

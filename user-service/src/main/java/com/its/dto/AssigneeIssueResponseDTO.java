package com.its.dto;

import java.util.List;

import lombok.Data;

@Data
public class AssigneeIssueResponseDTO {
    private UserResponseDTO assignee;
    private int issueCount;
    private List<IssueDTO> issues; 
}

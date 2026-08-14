package com.its.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OwnerIssueResponseDTO {

	private UserDTO owner;
    private int issueCount;
    private List<IssueResponseDTO> issues;
}

package com.its.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponseDTO {

	private Integer id;
    private String projectName;
    private Integer projectOwner;
    private LocalDate startDate;
    private LocalDate endDate;
}

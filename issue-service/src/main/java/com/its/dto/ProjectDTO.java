package com.its.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class ProjectDTO {

	private Integer id;
    private String projectName;
    private Integer projectOwner;
    private LocalDate startDate;
    private LocalDate endDate;
}

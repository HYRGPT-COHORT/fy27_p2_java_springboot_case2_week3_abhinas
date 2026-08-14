package com.its.dto;

import com.its.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponseDTO {

	private String message;
	private Integer userId;
	private String name;
	private Role role;
}

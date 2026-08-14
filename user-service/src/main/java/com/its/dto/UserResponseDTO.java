package com.its.dto;

import com.its.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {

	private Integer userId;
	private String name;
	private String email;
	private String profile;
	private Role role;
}

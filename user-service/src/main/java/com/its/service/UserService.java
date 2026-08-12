package com.its.service;

import java.util.List;

import com.its.dto.IssueDTO;
import com.its.dto.LoginRequestDTO;
import com.its.dto.LoginResponseDTO;
import com.its.dto.ProjectDTO;
import com.its.dto.UserRequestDTO;
import com.its.dto.UserResponseDTO;

public interface UserService {

	public UserResponseDTO createUser(UserRequestDTO request);

	public List<UserResponseDTO> getAllUsers();

	public UserResponseDTO getUserById(Integer userId);

	public LoginResponseDTO login(LoginRequestDTO request);

	public List<IssueDTO> getIssuesByUserId(Integer userId);

	public List<IssueDTO> getIssuesByUsername(String username);

	public List<ProjectDTO> getProjectsByUser(Integer userId);
}

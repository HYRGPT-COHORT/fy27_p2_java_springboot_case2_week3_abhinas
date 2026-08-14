package com.its.service;

import java.util.List;

import com.its.dto.AssigneeIssueResponseDTO;
import com.its.dto.IssueDTO;
import com.its.dto.LoginRequestDTO;
import com.its.dto.LoginResponseDTO;
import com.its.dto.ProjectDTO;
import com.its.dto.UserRequestDTO;
import com.its.dto.UserResponseDTO;

/** Defines business operations supported by the user service. */
public interface UserService {

	/** Creates a new user from the supplied request data. */
    UserResponseDTO createUser(UserRequestDTO request);

    /** Retrieves all users as response DTOs. */
    List<UserResponseDTO> getAllUsers();

    /** Retrieves a user by its unique identifier. */
    UserResponseDTO getUserById(Integer userId);

    /** Authenticates a user and returns login details. */
    LoginResponseDTO login(LoginRequestDTO request);

    /** Retrieves issues assigned to a user by user ID. */
    AssigneeIssueResponseDTO getIssuesByUserId(Integer userId);

    /** Retrieves issues assigned to a user by username. */
    AssigneeIssueResponseDTO getIssuesByUsername(String username);

    /** Retrieves projects owned by the specified user. */
    List<ProjectDTO> getProjectsByUser(Integer userId);
}

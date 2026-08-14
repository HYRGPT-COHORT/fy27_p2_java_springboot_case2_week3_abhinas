package com.its.service.impl;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.its.client.IssueFeign;
import com.its.dto.AssigneeIssueResponseDTO;
import com.its.dto.IssueDTO;
import com.its.dto.LoginRequestDTO;
import com.its.dto.LoginResponseDTO;
import com.its.dto.ProjectDTO;
import com.its.dto.UserRequestDTO;
import com.its.dto.UserResponseDTO;
import com.its.entity.User;
import com.its.exception.DuplicateUserException;
import com.its.exception.InvalidCredentialsException;
import com.its.exception.UserNotFoundException;
import com.its.repository.UserRepository;
import com.its.service.UserService;

/**
 * Implements business operations for user management and service integration.
 */
@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final IssueFeign issueFeign;
	private final RestTemplate restTemplate;

	public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, IssueFeign issueFeign,
			RestTemplate restTemplate) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.issueFeign = issueFeign;
		this.restTemplate = restTemplate;
	}

	/**
	 * Creates a new user after checking email uniqueness and encoding the password.
	 */
	@Override
	public UserResponseDTO createUser(UserRequestDTO request) {
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new DuplicateUserException("User already exists with email: " + request.getEmail());
		}
		User user = new User();
		user.setName(request.getName());
		user.setEmail(request.getEmail());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setProfile(request.getProfile());
		user.setRole(request.getRole());

		return toResponse(userRepository.save(user));
	}

	/**
	 * Retrieves all users and converts them into response DTOs.
	 */
	@Override
	public List<UserResponseDTO> getAllUsers() {
		return userRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
	}

	/**
	 * Retrieves a user by identifier or throws an exception when unavailable.
	 */
	@Override
	public UserResponseDTO getUserById(Integer userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
		return toResponse(user);
	}

	/**
	 * Authenticates a user using the supplied email and password.
	 */
	@Override
	public LoginResponseDTO login(LoginRequestDTO request) {
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

		if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new InvalidCredentialsException("Invalid email or password");
		}
		return new LoginResponseDTO("Login successful", user.getUserId(), user.getName(), user.getRole());
	}

	/**
	 * Converts a User entity into a UserResponseDTO without exposing sensitive
	 * data.
	 * 
	 * @param user
	 * @return
	 */
	private UserResponseDTO toResponse(User user) {
		return new UserResponseDTO(user.getUserId(), user.getName(), user.getEmail(), user.getProfile(),
				user.getRole());
	}

	/**
	 * Retrieves issues assigned to a user after validating that the user exists.
	 */
	@Override
	public AssigneeIssueResponseDTO getIssuesByUserId(Integer userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
		AssigneeIssueResponseDTO response = issueFeign.getIssuesByAssignee(userId);
		response.setAssignee(new UserResponseDTO(user.getUserId(),user.getName(),user.getEmail(),user.getProfile(),user.getRole()));
	    return response;
	}

	/**
	 * Retrieves issues using a username after resolving the user's identifier.
	 */
	@Override
	public AssigneeIssueResponseDTO getIssuesByUsername(String username) {
		User user = userRepository.findByName(username)
				.orElseThrow(() -> new UserNotFoundException("User not found with name: " + username));
		AssigneeIssueResponseDTO response = issueFeign.getIssuesByAssignee(user.getUserId());
		response.setAssignee(new UserResponseDTO(user.getUserId(),user.getName(),user.getEmail(),user.getProfile(),user.getRole()));
		return response;
	}

	/**
	 * Retrieves projects owned by a user from the project service.
	 */
	@Override
	public List<ProjectDTO> getProjectsByUser(Integer userId) {
		userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
		String url = "http://project-service/api/projects/owner/" + userId;
		ProjectDTO[] projects = restTemplate.getForObject(url, ProjectDTO[].class);
		return projects == null ? List.of() : Arrays.asList(projects);
	}
}

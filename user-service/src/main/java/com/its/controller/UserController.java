package com.its.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.its.dto.AssigneeIssueResponseDTO;
import com.its.dto.IssueDTO;
import com.its.dto.LoginRequestDTO;
import com.its.dto.LoginResponseDTO;
import com.its.dto.ProjectDTO;
import com.its.dto.UserRequestDTO;
import com.its.dto.UserResponseDTO;
import com.its.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Exposes REST endpoints for user management and user-related resources. */
@RestController
@RequestMapping("/api/users")
@Tag(name = "User Service", description = "Endpoints for user management and login")
public class UserController {

	private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Creates a user and returns the created user with HTTP 201 status.
     * @param request
     * @return
     */
    @Operation(summary = "Create a new user (sign up)")
    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO request) {
        return new ResponseEntity<>(userService.createUser(request), HttpStatus.CREATED);
    }

    /**
     * Returns all registered users with HTTP 200 status.
     * @return
     */
    @Operation(summary = "Retrieve all users")
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * Returns a user identified by its ID.
     * @param userId
     * @return
     */
    @Operation(summary = "Retrieve a user by ID")
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Integer userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    /**
     * Authenticates a user using the supplied login credentials.
     * @param request
     * @return
     */
    @Operation(summary = "Authenticate a user (login)")
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(userService.login(request));
    }

    /**
     * Returns issues assigned to the specified user ID.
     * @param userId
     * @return
     */
    @Operation(summary = "[STUB] Get issues assigned to a user by ID (inter-service)")
    @GetMapping("/{userId}/issues")
    public ResponseEntity<AssigneeIssueResponseDTO> getIssuesByUserId(@PathVariable Integer userId) {
        return ResponseEntity.ok(userService.getIssuesByUserId(userId));
    }

    /**
     * Returns issues assigned to the user with the specified username.
     * @param username
     * @return
     */
    @Operation(summary = "[STUB] Get issues assigned to a user by username (inter-service)")
    @GetMapping("/username/{username}/issues")
    public ResponseEntity<AssigneeIssueResponseDTO> getIssuesByUsername(@PathVariable String username) {
        return ResponseEntity.ok(userService.getIssuesByUsername(username));
    }
    
    /**
     * Returns projects owned by the specified user.
     * @param userId
     * @return
     */
    @Operation(summary = "[STUB] Get projects assigned to a user by ID (inter-service)")
    @GetMapping("/{userId}/projects")
    public ResponseEntity<List<ProjectDTO>> getProjectsByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(userService.getProjectsByUser(userId));
    }
}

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

import com.its.dto.IssueDTO;
import com.its.dto.LoginRequestDTO;
import com.its.dto.LoginResponseDTO;
import com.its.dto.ProjectDTO;
import com.its.dto.UserRequestDTO;
import com.its.dto.UserResponseDTO;
import com.its.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO request) {
        return new ResponseEntity<>(userService.createUser(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Integer userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(userService.login(request));
    }

    @GetMapping("/{userId}/issues")
    public ResponseEntity<List<IssueDTO>> getIssuesByUserId(@PathVariable Integer userId) {
        return ResponseEntity.ok(userService.getIssuesByUserId(userId));
    }

    @GetMapping("/username/{username}/issues")
    public ResponseEntity<List<IssueDTO>> getIssuesByUsername(@PathVariable String username) {
        return ResponseEntity.ok(userService.getIssuesByUsername(username));
    }
    
    @GetMapping("/{userId}/projects")
    public ResponseEntity<List<ProjectDTO>> getProjectsByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(userService.getProjectsByUser(userId));
    }
}

package com.its.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.its.dto.UserDTO;

/** Declares a Feign client for retrieving user data from the User Service. */
@FeignClient(name = "user-service")
public interface UserFeign {

	/** Retrieves a user using their unique user identifier. */
	@GetMapping("/api/users/{userId}")
	UserDTO getUserById(@PathVariable Integer userId);
}

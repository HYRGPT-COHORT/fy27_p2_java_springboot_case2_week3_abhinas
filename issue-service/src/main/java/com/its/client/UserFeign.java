package com.its.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.its.dto.UserDTO;

@FeignClient(name = "user-service")
public interface UserFeign {

	@GetMapping("/api/users/{userId}")
	UserDTO getUserById(@PathVariable Integer userId);
}

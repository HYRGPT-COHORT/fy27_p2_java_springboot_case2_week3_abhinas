package com.its.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.its.entity.User;

/** Provides database operations for User entities. */
public interface UserRepository extends JpaRepository<User, Integer> {

	Optional<User> findByEmail(String email);

	Optional<User> findByName(String name);

	boolean existsByEmail(String email);
}

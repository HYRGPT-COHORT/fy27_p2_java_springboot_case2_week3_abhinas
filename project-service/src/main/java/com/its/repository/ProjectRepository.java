package com.its.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.its.entity.Project;

/** Provides database access operations for Project entities. */
public interface ProjectRepository extends JpaRepository<Project, Integer>{
	
    List<Project> findByProjectOwner(Integer ownerId);

    List<Project> findByProjectName(String projectName);
}

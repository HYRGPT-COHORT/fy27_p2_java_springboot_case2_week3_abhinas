package com.its.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.its.entity.Issue;

/** Provides database access and custom query operations for Issue entities. */
public interface IssueRepository extends JpaRepository<Issue, Integer> {

	List<Issue> findByProject(Integer projectId);

	List<Issue> findByCreatedBy(Integer ownerId);

	List<Issue> findByAssignee(Integer assigneeId);
	
	@Modifying
	@Transactional
	@Query("DELETE FROM Issue i WHERE i.project = :projectId")
	int deleteByProject(Integer projectId);
}

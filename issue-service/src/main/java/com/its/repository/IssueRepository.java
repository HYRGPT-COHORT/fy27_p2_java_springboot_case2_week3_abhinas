package com.its.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.its.entity.Issue;

public interface IssueRepository extends JpaRepository<Issue, Integer> {

	List<Issue> findByProject(Integer projectId);

	List<Issue> findByCreatedBy(Integer ownerId);

	List<Issue> findByAssignee(Integer assigneeId);
}

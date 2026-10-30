package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.ApiKeys;
import com.example.demo.entity.Projects;

import java.util.List;

public interface ApiKeysRepository extends JpaRepository<ApiKeys, Long> {
	
	List<ApiKeys> findByProject(Projects project);

	List<ApiKeys> findByProjectId(Long projectId);

	List<ApiKeys> findByProject_User_Id(Long userId);

	@Query("SELECT a FROM ApiKeys a WHERE a.project.user.id = :userId")
	List<ApiKeys> findByUserId(@Param("userId") Long userId);

	@Query("SELECT a FROM ApiKeys a JOIN FETCH a.project p WHERE p.user.id = :userId")
	List<ApiKeys> findWithProjectByUserId(@Param("userId") Long userId);

	boolean existsByApiKey(String apiKey);
}

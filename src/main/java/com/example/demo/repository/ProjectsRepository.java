package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Projects;
import com.example.demo.entity.Users;

import java.util.List;


public interface ProjectsRepository extends JpaRepository<Projects, Long> {
	List<Projects> findByUser(Users user);
	List<Projects> findByUserId(Long userId);
}

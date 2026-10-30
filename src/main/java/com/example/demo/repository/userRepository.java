package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Users;

public interface userRepository extends JpaRepository<Users, Long>{
	
	public Users findByEmail(String email);

	public boolean existsByEmail(String email);
}

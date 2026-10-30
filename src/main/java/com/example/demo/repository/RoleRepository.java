package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Roles;

public interface RoleRepository extends JpaRepository<Roles, Long> 
{
	public Roles findByRoleName(String roleName);

	public boolean existsByRoleName(String roleName);
}

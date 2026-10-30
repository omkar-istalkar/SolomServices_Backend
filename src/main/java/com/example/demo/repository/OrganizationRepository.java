package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.OrganizationDetails;

public interface OrganizationRepository extends JpaRepository<OrganizationDetails, Long> {
	public OrganizationDetails findByOrgName(String orgName);
}

package com.example.demo.dto;

import java.time.LocalDate;

public class CreateProjectResponse 
{
	private String projectName;
	private String projectDescription;
	private Boolean status;
	private Integer usersCount;
	private LocalDate createdAt;
	
	public CreateProjectResponse(String projectName, String projectDescription, Boolean status, Integer usersCount,
			LocalDate createdAt) 
	{
		this.projectName = projectName;
		this.projectDescription = projectDescription;
		this.status = status;
		this.usersCount = usersCount;
		this.createdAt = createdAt;
	}

	public String getProjectName() {
		return projectName;
	}

	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}

	public String getProjectDescription() {
		return projectDescription;
	}

	public void setProjectDescription(String projectDescription) {
		this.projectDescription = projectDescription;
	}

	public Boolean getStatus() {
		return status;
	}

	public void setStatus(Boolean status) {
		this.status = status;
	}

	public Integer getUsersCount() {
		return usersCount;
	}

	public void setUsersCount(Integer usersCount) {
		this.usersCount = usersCount;
	}

	public LocalDate getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDate createdAt) {
		this.createdAt = createdAt;
	}
}
package com.example.demo.dto;

public class CreateProjectRequest 
{
	private String projectName;
	private String projectDescription;
	private Boolean status = true;
	
	public CreateProjectRequest(String projectName, String projectDescription, Boolean status, Integer userId) {
		super();
		this.projectName = projectName;
		this.projectDescription = projectDescription;
		this.status = status;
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
}

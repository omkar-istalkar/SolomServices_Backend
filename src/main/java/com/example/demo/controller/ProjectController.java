package com.example.demo.controller;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.CreateProjectRequest;
import com.example.demo.dto.CreateProjectResponse;
import com.example.demo.entity.Projects;
import com.example.demo.services.projectService;

@RestController
@RequestMapping("/api/projects")
public class ProjectController 
{
	public final projectService projService;
	
	public ProjectController( projectService projService) 
	{
		this.projService = projService;
	}
	
	@PostMapping("/createProject")
	public ResponseEntity<CreateProjectResponse> createProject(@RequestBody CreateProjectRequest req, Authentication authentication){
		Long userID = Long.parseLong(authentication.getName());
		
		return this.projService.createProject(req, userID);
	}
	
	@GetMapping("/getProjects")
	public List<Projects> getAllProjects(Authentication auth){
		
		return this.projService.getProjects(Long.parseLong(auth.getName()));
	}
	
	@GetMapping("/deleteProject")
	public String deleteProject(@RequestParam Integer projectId, Authentication auth) {
		return this.projService.deleteProject(projectId, Integer.parseInt(auth.getName()));
	}
	
	@GetMapping("/getProject")
	public Map<String, String> getProject(@RequestParam Integer ProjectId, Authentication auth) {
		Projects proj = projService.getSpecificProject(ProjectId, Integer.parseInt(auth.getName()));
		Map<String, String> response = new HashMap<>();
		response.put("projectName", proj.getProjectName());
		response.put("projectDescription", proj.getProjectDescription());
		response.put("status", proj.getStatus().toString());
		response.put("createdAt", proj.getCreatedAt().toString());
		response.put("updatedAt", proj.getUpdatedAt().toString());
		
		return response;
	}
	
	@PostMapping("/updateProject")
	public String updateProject(@RequestBody Map<String, String> req, Authentication auth){
		return projService.updateProject(req, Integer.parseInt(auth.getName()));
	}
}
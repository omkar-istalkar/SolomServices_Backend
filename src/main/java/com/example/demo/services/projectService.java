package com.example.demo.services;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.demo.dto.CreateProjectRequest;
import com.example.demo.dto.CreateProjectResponse;
import com.example.demo.entity.Projects;
import com.example.demo.entity.Users;
import com.example.demo.repository.ProjectsRepository;
import com.example.demo.repository.userRepository;

@Service
public class projectService 
{
	private ProjectsRepository projectsRepository;
	private userRepository userRepo;
	
	public projectService(ProjectsRepository projectsRepository, userRepository userRepo) {
		this.projectsRepository = projectsRepository;
		this.userRepo = userRepo;
	}
	
	//Method to create project
	public ResponseEntity<CreateProjectResponse> createProject(CreateProjectRequest req, Long userId) {

	    // Validate request
	    if (req == null) {
	        throw new RuntimeException("Project request cannot be null");
	    }

	    if (userId== null) {
	        throw new RuntimeException("User ID is required");
	    }

	    if (req.getProjectName() == null || req.getProjectName().trim().isEmpty()) {
	        throw new RuntimeException("Project name is required");
	    }

	    // Find user
	    Optional<Users> user = userRepo.findById(userId);

	    if (user.isEmpty()) {
	        throw new RuntimeException(
	                "User not found with ID: " + userId
	        );
	    }

	    try {

	        Projects project = new Projects();

	        project.setProjectName(req.getProjectName());
	        project.setProjectDescription(req.getProjectDescription());
	        project.setStatus(true);
	        project.setUser(user.get());

	        Projects savedProject = projectsRepository.save(project);

	        CreateProjectResponse response =
	                new CreateProjectResponse(
	                        savedProject.getProjectName(),
	                        savedProject.getProjectDescription(),
	                        true,
	                        500,
	                        savedProject.getCreatedAt()
	                );

	        return ResponseEntity
	                .status(HttpStatus.CREATED)
	                .body(response);

	    } catch (Exception e) {

	        throw new RuntimeException(
	                "Failed to create project: " + e.getMessage(),
	                e
	        );
	    }
	}
	
	//Method to get list of all projects
	public List<Projects> getProjects(Long userId){
		if (userId== null) 
		{
			throw new RuntimeException("User ID is required");
		}

		Optional<Users> user = userRepo.findById(userId);
		
		return projectsRepository.findByUser(user.get()); 
	}

	//Method to delete single project with provided id
	public String deleteProject(Integer id, Integer userId ) {

	    if (id == null) {
	        return "Project ID is required";
	    }

	    try {

	        if (!projectsRepository.existsById(id.longValue())) {
	            return "Project with id: " + id + " not found";
	        }

	        Optional<Projects> proj = projectsRepository.findById((long)id);
	        if(proj.get().getUser().getId() != (long)userId) throw new RuntimeException("You don't have access to this project");
	        
	        projectsRepository.deleteById(id.longValue());

	        return "Project with id: " + id +
	               " deleted successfully";

	    } catch (Exception error) {

	        return "Unable to delete the project with id: " + id +
	               " because of error: " + error.getMessage();
	    }
	}
	
	//Method to get specific project details
	public Projects getSpecificProject(Integer projectId, Integer userId ) {
		
		if(projectId == null) {
			throw new RuntimeException("Project ID not found");
		}
		
		try {
			Optional<Projects> proj = projectsRepository.findById((long) projectId);
			if (proj.get().getUser().getId() != (long)userId) throw new RuntimeException("You don't have access to this project");
			return proj.get();
		} catch (Exception error) {
			throw new RuntimeException("Got Error while finding project. Error: "+error);
		}
	}
	
	//Method to update specific project details
	public String updateProject(Map<String, String> req, Integer userId) {

		if (req == null || !req.containsKey("projectId")) {
	        throw new RuntimeException("Project ID is required");
		}

		Long projectId = Long.parseLong(req.get("projectId"));
	
		try {
			Optional<Projects> proj = projectsRepository.findById(projectId);
			if(proj == null) return "Project not found";
			if(proj.get().getUser().getId() != (long)userId) throw new RuntimeException("You don't have access to this project");
			if(req.get("projectName") != null) proj.get().setProjectName(req.get("projectName"));
			if(req.get("projectDescription") != null) proj.get().setProjectDescription(req.get("projectDescription"));
			if(req.get("projectStatus") != null) proj.get().setStatus(Boolean.parseBoolean(req.get("projectStatus")));
			
			projectsRepository.save(proj.get());
			return "Project updated successfully";
		} catch( Exception error) {
			throw new RuntimeException("Got error while updating project.\nError: "+ error);
		}
	}
}

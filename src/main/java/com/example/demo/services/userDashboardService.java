package com.example.demo.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.ApiKeys;
import com.example.demo.repository.ApiKeysRepository;
import com.example.demo.repository.ProjectsRepository;
import com.example.demo.repository.userRepository;

@Service
public class userDashboardService {
	private ProjectsRepository projRepository;
	private userRepository userRepo;
	private ApiKeysRepository apiRepository;

	public userDashboardService(ProjectsRepository projRepository, userRepository userRepo,
			ApiKeysRepository apiRepository) {
		this.projRepository = projRepository;
		this.userRepo = userRepo;
		this.apiRepository = apiRepository;
	}

	public List<Long> getStatics(Integer userId) {
		List<Long> statics = new ArrayList<>();
		Long totalProjects = projRepository.count();
		Long totalUser = userRepo.count();
		List<ApiKeys> apis = (userId != null) ? apiRepository.findByUserId(userId.longValue()) : new ArrayList<>();
		Long totalApiKeys = (long) apis.size();
		statics.add(totalProjects);
		statics.add(totalUser);
		statics.add(0l);
		statics.add(totalApiKeys);
		return statics;
	}
}

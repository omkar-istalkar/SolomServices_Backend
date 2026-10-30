package com.example.demo.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.ApiOverviewActivityResponse;
import com.example.demo.dto.ApiOverviewProjectResponse;
import com.example.demo.dto.ApiOverviewResponse;
import com.example.demo.entity.ApiKeys;
import com.example.demo.entity.Projects;
import com.example.demo.repository.ApiKeysRepository;
import com.example.demo.repository.ProjectsRepository;

@Service
public class ApiOverviewService {

    private final ProjectsRepository projectsRepository;
    private final ApiKeysRepository apiKeysRepository;

    public ApiOverviewService(
            ProjectsRepository projectsRepository,
            ApiKeysRepository apiKeysRepository) {
        this.projectsRepository = projectsRepository;
        this.apiKeysRepository = apiKeysRepository;
    }

    @Transactional(readOnly = true)
    public ApiOverviewResponse getOverview(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("Authenticated user is required.");
        }

        List<Projects> projects = projectsRepository.findByUserId(userId);
        List<ApiKeys> keys = apiKeysRepository.findWithProjectByUserId(userId);

        Map<Long, List<ApiKeys>> keysByProject = new HashMap<>();
        for (ApiKeys key : keys) {
            keysByProject
                    .computeIfAbsent(key.getProject().getId(), ignored -> new ArrayList<>())
                    .add(key);
        }

        List<ApiOverviewProjectResponse> projectResponses = projects.stream()
                .map(project -> {
                    List<ApiKeys> projectKeys = keysByProject.getOrDefault(project.getId(), List.of());
                    long activeKeys = projectKeys.stream()
                            .filter(key -> "ACTIVE".equalsIgnoreCase(key.getStatus()))
                            .count();

                    return new ApiOverviewProjectResponse(
                            project.getId(),
                            project.getProjectName(),
                            project.getProjectDescription(),
                            project.getStatus(),
                            project.getCreatedAt(),
                            projectKeys.size(),
                            activeKeys);
                })
                .toList();

        List<ApiOverviewActivityResponse> activities = keys.stream()
                .map(key -> toActivityResponse(key))
                .sorted(Comparator.comparing(
                        ApiOverviewActivityResponse::getActivityAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(10)
                .toList();

        long activeKeys = keys.stream()
                .filter(key -> "ACTIVE".equalsIgnoreCase(key.getStatus()))
                .count();

        return new ApiOverviewResponse(
                projects.size(),
                keys.size(),
                activeKeys,
                null,
                null,
                null,
                projectResponses,
                activities);
    }

    private ApiOverviewActivityResponse toActivityResponse(ApiKeys key) {
        LocalDateTime lastUsedAt = key.getLastUsedAt();
        LocalDateTime createdAt = key.getCreatedAt();
        boolean hasUsageTimestamp = lastUsedAt != null;

        return new ApiOverviewActivityResponse(
                key.getId(),
                key.getProject().getProjectName(),
                key.getEnvironment(),
                key.getStatus(),
                createdAt,
                lastUsedAt,
                hasUsageTimestamp ? lastUsedAt : createdAt,
                hasUsageTimestamp ? "LAST_USED" : "CREATED");
    }
}

package com.example.demo.dto;

import java.util.List;

public class ApiOverviewResponse {

    private final long totalProjects;
    private final long totalApiKeys;
    private final long activeApiKeys;
    private final Long totalUsers;
    private final Long totalRequests;
    private final Double successRate;
    private final List<ApiOverviewProjectResponse> projects;
    private final List<ApiOverviewActivityResponse> recentActivity;

    public ApiOverviewResponse(
            long totalProjects,
            long totalApiKeys,
            long activeApiKeys,
            Long totalUsers,
            Long totalRequests,
            Double successRate,
            List<ApiOverviewProjectResponse> projects,
            List<ApiOverviewActivityResponse> recentActivity) {
        this.totalProjects = totalProjects;
        this.totalApiKeys = totalApiKeys;
        this.activeApiKeys = activeApiKeys;
        this.totalUsers = totalUsers;
        this.totalRequests = totalRequests;
        this.successRate = successRate;
        this.projects = projects;
        this.recentActivity = recentActivity;
    }

    public long getTotalProjects() {
        return totalProjects;
    }

    public long getTotalApiKeys() {
        return totalApiKeys;
    }

    public long getActiveApiKeys() {
        return activeApiKeys;
    }

    public Long getTotalUsers() {
        return totalUsers;
    }

    public Long getTotalRequests() {
        return totalRequests;
    }

    public Double getSuccessRate() {
        return successRate;
    }

    public List<ApiOverviewProjectResponse> getProjects() {
        return projects;
    }

    public List<ApiOverviewActivityResponse> getRecentActivity() {
        return recentActivity;
    }
}

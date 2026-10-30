package com.example.demo.dto;

import java.time.LocalDate;

public class ApiOverviewProjectResponse {

    private final Long projectId;
    private final String projectName;
    private final String projectDescription;
    private final Boolean status;
    private final LocalDate createdAt;
    private final long totalApiKeys;
    private final long activeApiKeys;

    public ApiOverviewProjectResponse(
            Long projectId,
            String projectName,
            String projectDescription,
            Boolean status,
            LocalDate createdAt,
            long totalApiKeys,
            long activeApiKeys) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.projectDescription = projectDescription;
        this.status = status;
        this.createdAt = createdAt;
        this.totalApiKeys = totalApiKeys;
        this.activeApiKeys = activeApiKeys;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public Boolean getStatus() {
        return status;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public long getTotalApiKeys() {
        return totalApiKeys;
    }

    public long getActiveApiKeys() {
        return activeApiKeys;
    }
}

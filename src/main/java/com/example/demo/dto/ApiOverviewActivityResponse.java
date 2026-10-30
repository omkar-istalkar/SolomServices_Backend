package com.example.demo.dto;

import java.time.LocalDateTime;

public class ApiOverviewActivityResponse {

    private final Long credentialId;
    private final String projectName;
    private final String environment;
    private final String status;
    private final LocalDateTime createdAt;
    private final LocalDateTime lastUsedAt;
    private final LocalDateTime activityAt;
    private final String activityType;

    public ApiOverviewActivityResponse(
            Long credentialId,
            String projectName,
            String environment,
            String status,
            LocalDateTime createdAt,
            LocalDateTime lastUsedAt,
            LocalDateTime activityAt,
            String activityType) {
        this.credentialId = credentialId;
        this.projectName = projectName;
        this.environment = environment;
        this.status = status;
        this.createdAt = createdAt;
        this.lastUsedAt = lastUsedAt;
        this.activityAt = activityAt;
        this.activityType = activityType;
    }

    public Long getCredentialId() {
        return credentialId;
    }

    public String getProjectName() {
        return projectName;
    }

    public String getEnvironment() {
        return environment;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }

    public LocalDateTime getActivityAt() {
        return activityAt;
    }

    public String getActivityType() {
        return activityType;
    }
}

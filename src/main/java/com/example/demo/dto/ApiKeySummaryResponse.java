package com.example.demo.dto;

import java.time.LocalDateTime;

public class ApiKeySummaryResponse {

    private Long id;
    private String apiKey;
    private String environment;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime lastUsedAt;

    public ApiKeySummaryResponse(
            Long id,
            String apiKey,
            String environment,
            String status,
            LocalDateTime createdAt,
            LocalDateTime lastUsedAt
    )
    {
        this.id = id;
        this.apiKey = apiKey;
        this.environment = environment;
        this.status = status;
        this.createdAt = createdAt;
        this.lastUsedAt = lastUsedAt;
    }

    public Long getId() {
        return id;
    }

    public String getApiKey() {
        return apiKey;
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
}

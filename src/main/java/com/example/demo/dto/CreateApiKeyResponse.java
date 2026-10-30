package com.example.demo.dto;

import java.time.LocalDateTime;

public class CreateApiKeyResponse 
{
    private Long id;
    private String apiKey;
    private String apiSecret;
    private String environment;
    private String status;
    private LocalDateTime createdAt;

    public CreateApiKeyResponse(
        Long id,
        String apiKey,
        String apiSecret,
        String environment,
        String status,
        LocalDateTime createdAt
    )
    {
        this.id = id;
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.environment = environment;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId()
    {
        return id;
    }

    public String getApiKey()
    {
        return apiKey;
    }

    public String getApiSecret()
    {
        return apiSecret;
    }

    public String getEnvironment()
    {
        return environment;
    }

    public String getStatus()
    {
        return status;
    }

    public LocalDateTime getCreatedAt()
    {
        return createdAt;
    }
}

package com.example.demo.dto;

public class CreateApiKeyRequest {
        
    private String environment = "TEST";

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

}

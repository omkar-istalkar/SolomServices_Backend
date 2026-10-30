package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ApiKeySummaryResponse;
import com.example.demo.dto.CreateApiKeyRequest;
import com.example.demo.dto.CreateApiKeyResponse;
import com.example.demo.services.ApiKeyService;

@RestController
@RequestMapping("/api/projects/{projectId}/api-keys")
public class ApiKeysController 
{

	private final ApiKeyService apiKeyService;

    public ApiKeysController(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @PostMapping
    public ResponseEntity<CreateApiKeyResponse> generateApiKey(
            @PathVariable Long projectId,
            @RequestBody(required = false) CreateApiKeyRequest request,
            Authentication authentication) {

        Long userId = Long.parseLong(authentication.getName());

        CreateApiKeyResponse response =
                apiKeyService.generateApiKey(
                        projectId, userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<ApiKeySummaryResponse>> getApiKeys(
            @PathVariable Long projectId,
            Authentication authentication) {

        Long userId = Long.parseLong(authentication.getName());

        return ResponseEntity.ok(
                apiKeyService.getApiKeys(projectId, userId));
    }

    // Revoke a credential
    @DeleteMapping("/{keyId}")
    public ResponseEntity<Void> revokeApiKey(
            @PathVariable Long projectId,
            @PathVariable Long keyId,
            Authentication authentication) {

        Long userId = Long.parseLong(authentication.getName());

        apiKeyService.revokeApiKey(projectId, keyId, userId);

        return ResponseEntity.noContent().build();
    }
}

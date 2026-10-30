package com.example.demo.services;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.ApiKeySummaryResponse;
import com.example.demo.dto.CreateApiKeyRequest;
import com.example.demo.dto.CreateApiKeyResponse;
import com.example.demo.entity.ApiKeys;
import com.example.demo.entity.Projects;
import com.example.demo.repository.ApiKeysRepository;
import com.example.demo.repository.ProjectsRepository;

import org.springframework.transaction.annotation.Transactional;

@Service        
public class ApiKeyService 
{
    private final ApiKeysRepository apiKeysRepository;
    private final ProjectsRepository projectsRepository;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public ApiKeyService(
        ApiKeysRepository apiKeysRepository,
        ProjectsRepository projectsRepository,
        PasswordEncoder passwordEncoder
    )
    {
        this.apiKeysRepository = apiKeysRepository;
        this.projectsRepository = projectsRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CreateApiKeyResponse generateApiKey(
        Long projectId,
        Long userId,
        CreateApiKeyRequest request
    )
    {
        if (projectId == null || userId == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project Id and authenticated user are required");
        }

        Projects project = projectsRepository.findById(projectId).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project not found"));

        if(project.getUserProject() == null || !userId.equals(project.getUserProject().getId())){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this project");
        }

        String environment = request == null || request.getEnvironment() == null ? "TEST" : request.getEnvironment().trim().toUpperCase(Locale.ROOT);

        if (!environment.equals("TEST") && !environment.equals("LIVE")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Environment must be LIVE or TEST");

        String apiKey;
        do{
            apiKey = "solom_"+environment.toLowerCase(Locale.ROOT)+"_pk_"+generateRandomValue();
        } while (apiKeysRepository.existsByApiKey(apiKey));

        String apiSecret = "solom_"+ environment.toLowerCase(Locale.ROOT) + "_sk_" + generateRandomValue();

        ApiKeys apiKeys = new ApiKeys();
        apiKeys.setApiKey(apiKey);
        apiKeys.setApiSecretHash(passwordEncoder.encode(apiSecret));
        apiKeys.setEnvironment(environment);
        apiKeys.setStatus("ACTIVE");
        apiKeys.setProject(project);

        ApiKeys saved = apiKeysRepository.save(apiKeys);

        return new CreateApiKeyResponse(saved.getId(), saved.getApiKey(), apiSecret, saved.getEnvironment(), saved.getStatus(), saved.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public List<ApiKeySummaryResponse> getApiKeys(Long projectId, Long userId){
        Projects projects = projectsRepository.findById(projectId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project Not Found"));

        if (projects.getUserProject() == null || !userId.equals(projects.getUserProject().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this project");
        }

        return apiKeysRepository.findByProjectId(projectId).stream().map(key -> new ApiKeySummaryResponse(key.getId(), maskApiKey(key.getApiKey()), key.getEnvironment(), key.getStatus(), key.getCreatedAt(), key.getLastUsedAt())).toList();
    }

    @Transactional
    public void revokeApiKey(
            Long projectId,
            Long keyId,
            Long userId) {

        Projects project = projectsRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found"));

        if (project.getUserProject() == null ||
                !userId.equals(project.getUserProject().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have access to this project");
        }

        ApiKeys key = apiKeysRepository.findById(keyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "API key not found"));

        if (!projectId.equals(key.getProject().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "API key not found in this project");
        }

        key.setStatus("REVOKED");
        apiKeysRepository.save(key);
    }

    private String generateRandomValue(){
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String  maskApiKey(String apiKey){
        if(apiKey == null || apiKey.length() <= 12) return "••••••••";
        return apiKey.substring(0, 12) + "••••••••";
    }
}
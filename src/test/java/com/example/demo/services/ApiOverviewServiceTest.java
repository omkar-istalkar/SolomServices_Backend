package com.example.demo.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.demo.dto.ApiOverviewResponse;
import com.example.demo.entity.ApiKeys;
import com.example.demo.entity.Projects;
import com.example.demo.repository.ApiKeysRepository;
import com.example.demo.repository.ProjectsRepository;

class ApiOverviewServiceTest {

    @Test
    void aggregatesOnlyAuthenticatedUsersProjectsAndCredentials() {
        ProjectsRepository projectsRepository = mock(ProjectsRepository.class);
        ApiKeysRepository apiKeysRepository = mock(ApiKeysRepository.class);
        ApiOverviewService service = new ApiOverviewService(projectsRepository, apiKeysRepository);

        Projects firstProject = project(10L, "Storefront");
        Projects secondProject = project(20L, "Mobile App");
        ApiKeys activeKey = apiKey(100L, firstProject, "ACTIVE");
        activeKey.setLastUsedAt(LocalDateTime.parse("2026-10-25T10:15:00"));
        ApiKeys revokedKey = apiKey(200L, secondProject, "REVOKED");

        when(projectsRepository.findByUserId(7L))
                .thenReturn(List.of(firstProject, secondProject));
        when(apiKeysRepository.findWithProjectByUserId(7L))
                .thenReturn(List.of(activeKey, revokedKey));

        ApiOverviewResponse response = service.getOverview(7L);

        assertEquals(2, response.getTotalProjects());
        assertEquals(2, response.getTotalApiKeys());
        assertEquals(1, response.getActiveApiKeys());
        assertNull(response.getTotalUsers());
        assertNull(response.getTotalRequests());
        assertNull(response.getSuccessRate());
        assertEquals(1, response.getProjects().get(0).getTotalApiKeys());
        assertEquals(1, response.getProjects().get(0).getActiveApiKeys());
        assertEquals(100L, response.getRecentActivity().get(0).getCredentialId());
        assertEquals("LAST_USED", response.getRecentActivity().get(0).getActivityType());
        verify(projectsRepository).findByUserId(7L);
        verify(apiKeysRepository).findWithProjectByUserId(7L);
    }

    private Projects project(Long id, String name) {
        Projects project = new Projects();
        project.setId(id);
        project.setProjectName(name);
        project.setStatus(true);
        return project;
    }

    private ApiKeys apiKey(Long id, Projects project, String status) {
        ApiKeys key = new ApiKeys();
        key.setId(id);
        key.setProject(project);
        key.setEnvironment("TEST");
        key.setStatus(status);
        return key;
    }
}

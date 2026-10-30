package com.example.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ApiOverviewResponse;
import com.example.demo.services.ApiOverviewService;

@RestController
@RequestMapping("/api/analytics")
public class ApiOverviewController {

    private final ApiOverviewService apiOverviewService;

    public ApiOverviewController(ApiOverviewService apiOverviewService) {
        this.apiOverviewService = apiOverviewService;
    }

    @GetMapping("/overview")
    public ApiOverviewResponse getOverview(Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        return apiOverviewService.getOverview(userId);
    }
}

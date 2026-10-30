package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.services.userDashboardService;

@RestController
@RequestMapping("/api/ud/")
public class userDashboardController
{
	private final userDashboardService udService;
	public userDashboardController(userDashboardService udService){
		this.udService = udService;
	}
	
	@GetMapping("statics")
	public List<Long> getStatics(@RequestParam Integer userId){
		return udService.getStatics(userId);
	}
}

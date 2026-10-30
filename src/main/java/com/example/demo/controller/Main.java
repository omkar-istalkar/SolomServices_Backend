package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.services.MainService;

@RestController()
@RequestMapping("/")
public class Main 
{
	private MainService mainService;
	
	public Main(MainService mainService) {
		this.mainService = mainService;
	}
	
	@GetMapping()
	public String getWorkingStatus() 
	{
		return "<h1>Backend connected successfully</h1>";
	}
	
	@GetMapping("/hello")
	public String getHello(@RequestParam() String name) {
		return mainService.sayHello(name);
	}
}

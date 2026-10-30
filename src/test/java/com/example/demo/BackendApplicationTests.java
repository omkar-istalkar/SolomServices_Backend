package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.example.demo.services.projectService;

@SpringBootTest
class BackendApplicationTests {

	@Autowired
	private projectService projService;

	@Test
	void contextLoads() {
	}

	@Test
	void testGetProjects() {
		var projects = projService.getProjects(2L);
		org.junit.jupiter.api.Assertions.assertFalse(projects.isEmpty());
	}

}

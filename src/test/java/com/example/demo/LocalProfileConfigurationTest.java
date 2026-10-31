package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class LocalProfileConfigurationTest {

	@Test
	void localProfileOverridesSharedEnvironmentPlaceholders() {
		new ApplicationContextRunner()
				.withInitializer(context -> {
					context.getEnvironment().setActiveProfiles("local");
					new ConfigDataApplicationContextInitializer().initialize(context);
				})
				.run(context -> {
					var environment = context.getEnvironment();
					assertTrue(environment.acceptsProfiles("local"));
					assertTrue(environment.getProperty("spring.datasource.url")
							.startsWith("jdbc:mysql://localhost:3306/"));
					assertNotNull(environment.getProperty("spring.datasource.username"));
					assertFalse(environment.getProperty("spring.datasource.password").isBlank());
					assertFalse(environment.getProperty("jwt.secret").isBlank());
				});
	}
}

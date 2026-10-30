package com.example.demo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.demo.entity.Roles;
import com.example.demo.entity.Users;
import com.example.demo.enums.RegistrationType;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.userRepository;

@Component
public class DataInitializer implements CommandLineRunner {
	
	private final RoleRepository roleRepo;
	private final userRepository userRepo;
	
	public DataInitializer(RoleRepository roleRepo, userRepository userRepo) {
		this.roleRepo = roleRepo;
		this.userRepo = userRepo;
	}

	@Override
	public void run( String... args ) {
		createRoleIfNotExists("USER", "This is default role created for users which has limited access");
		createRoleIfNotExists("ADMIN", "This is admin role which has full access limited to only me.");
		createUserIfNotExists("omkar.istalkar@gmail.com", "My village near latur on boundry also.", "Omkar Istalkar", "9284920417", "$2a$10$1XFLdsgaSK3zOHRAHAFCjOZJVJldXPnR.QzAhbqZF1sFxkLtQIfL2", "ADMIN");
	}
	
	private void createRoleIfNotExists(String roleName, String description) {
		
		if(!roleRepo.existsByRoleName(roleName)) {
			Roles role = new Roles();
			role.setRoleName(roleName);
			role.setDescription(description);
			role.setIsActive(true);
			roleRepo.save(role);
		}
	}
	
	private void createUserIfNotExists(String email, String address, String fullName, String mobileNo, String password, String roleName) {
		if(!userRepo.existsByEmail(email)) {
			Users user = new Users();
			user.setEmail(email);
			user.setAddress(address);
			user.setFull_name(fullName);
			user.setMobileNumber(mobileNo);
			user.setPassword(password);
			user.setRegistrationType(RegistrationType.INDIVIDUAL);
			user.setRole(roleRepo.findByRoleName(roleName));
			
			userRepo.save(user);
		}
	}
}

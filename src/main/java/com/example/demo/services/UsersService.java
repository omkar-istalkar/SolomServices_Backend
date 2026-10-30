package com.example.demo.services;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.dto.LoginUserRequest;
import com.example.demo.dto.LoginUserResponse;
import com.example.demo.dto.RegisterUserRequest;
import com.example.demo.entity.OrganizationDetails;
import com.example.demo.entity.Roles;
import com.example.demo.entity.Users;
import com.example.demo.enums.RegistrationType;
import com.example.demo.repository.OrganizationRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.userRepository;

@Service
public class UsersService {

    private final userRepository repository;
    private final RoleRepository roleRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UsersService(
            userRepository repository,
            RoleRepository roleRepository,
            OrganizationRepository organizationRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.repository = repository;
        this.roleRepository = roleRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // =========================
    // REGISTER USER
    // =========================

    public ResponseEntity<?> registerUser(RegisterUserRequest req) {

        // Check whether email already exists
        Users user = repository.findByEmail(req.getEmail());

        if (user != null) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Email Already exists");
        }

        // Get default USER role
        Roles role = roleRepository.findByRoleName("USER");

        // Create new user
        Users newUser = new Users();

        newUser.setAddress(req.getAddress());
        newUser.setEmail(req.getEmail());
        newUser.setFull_name(req.getFullName());
        newUser.setMobileNumber(req.getMobileNumber());

        // Hash password before storing
        String hashedPassword =
                passwordEncoder.encode(req.getPassword());

        newUser.setPassword(hashedPassword);

        newUser.setRegistrationType(req.getRegType());
        newUser.setRole(role);

        // =========================
        // ORGANIZATION REGISTRATION
        // =========================

        if (RegistrationType.ORGANIZATION.equals(req.getRegType())) {

            OrganizationDetails organization =
                    organizationRepository.findByOrgName(req.getOrgName());

            if (organization != null) {

                // Existing organization
                newUser.setOrganizationDetails(organization);

            } else {

                // Create new organization
                OrganizationDetails org =
                        new OrganizationDetails();

                org.setAddress(req.getOrgAddress());
                org.setIsActive(true);
                org.setCreatedAt(LocalDate.now());
                org.setOrgName(req.getOrgName());
                org.setPhoneNumber(req.getOrgPhoneNumber());

                organizationRepository.save(org);

                newUser.setOrganizationDetails(org);
            }
        }

        // Save user
        repository.save(newUser);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                    "User registered successfully with userId : "
                    + newUser.getId()
                );
    }

    // =========================
    // LOGIN USER
    // =========================

    public ResponseEntity<?> loginUser(LoginUserRequest req) {

        // Find user by email
        Users user = repository.findByEmail(req.getEmail());

        if (user == null) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("User not found. Register user first");
        }

        // Verify password against stored BCrypt hash
        boolean passwordMatches =
                passwordEncoder.matches(
                        req.getPassword(),
                        user.getPassword()
                );

        if (passwordMatches) {
        	String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getEmail());
        	
        	LoginUserResponse response = new LoginUserResponse( user.getFull_name(),user.getEmail(), user.getRole().getRoleName(), user.getId(), "User Login Successfull", token);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(response);
        }

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Enter correct password.");
    }
}
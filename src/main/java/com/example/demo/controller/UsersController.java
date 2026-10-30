package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.LoginUserRequest;
import com.example.demo.dto.RegisterUserRequest;
import com.example.demo.services.UsersService;

@RestController
@RequestMapping("/api/users")
public class UsersController {

    private final UsersService usersService;

    public UsersController(UsersService usersService) {
        this.usersService = usersService;
    }

    @PostMapping("/register-user")
    public ResponseEntity<?> registerUser(
            @RequestBody RegisterUserRequest req) {

        return usersService.registerUser(req);
    }

    @PostMapping("/login-user")
    public ResponseEntity<?> loginUser(
            @RequestBody LoginUserRequest req) {

        return usersService.loginUser(req);
    }
}
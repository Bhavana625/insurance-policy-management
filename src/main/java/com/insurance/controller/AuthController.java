package com.insurance.controller;

import com.insurance.dto.RegisterRequest;
import com.insurance.dto.UserResponse;
import com.insurance.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    /** Used by the login page: returns 200 with the profile if the credentials are correct. */
    @GetMapping("/me")
    public UserResponse me(Principal principal) {
        return userService.getProfile(principal.getName());
    }
}

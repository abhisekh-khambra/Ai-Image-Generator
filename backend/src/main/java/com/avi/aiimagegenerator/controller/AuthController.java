package com.avi.aiimagegenerator.controller;

import com.avi.aiimagegenerator.dto.AuthDtos.AuthResponse;
import com.avi.aiimagegenerator.dto.AuthDtos.LoginRequest;
import com.avi.aiimagegenerator.dto.AuthDtos.RegisterRequest;
import com.avi.aiimagegenerator.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}

package com.avi.aiimagegenerator.service;

import com.avi.aiimagegenerator.domain.Role;
import com.avi.aiimagegenerator.domain.User;
import com.avi.aiimagegenerator.dto.AuthDtos.AuthResponse;
import com.avi.aiimagegenerator.dto.AuthDtos.LoginRequest;
import com.avi.aiimagegenerator.dto.AuthDtos.RegisterRequest;
import com.avi.aiimagegenerator.dto.AuthDtos.UserResponse;
import com.avi.aiimagegenerator.exception.ApiException;
import com.avi.aiimagegenerator.repository.UserRepository;
import com.avi.aiimagegenerator.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        users.save(user);
        return authResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.email().trim().toLowerCase(),
                request.password()
        ));
        User user = users.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return authResponse(user);
    }

    private AuthResponse authResponse(User user) {
        String token = jwtService.generateToken(user, Map.of("role", user.getRole().name(), "name", user.getName()));
        return new AuthResponse(token, "Bearer", new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole()));
    }
}

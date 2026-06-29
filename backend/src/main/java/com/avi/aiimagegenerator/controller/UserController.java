package com.avi.aiimagegenerator.controller;

import com.avi.aiimagegenerator.domain.User;
import com.avi.aiimagegenerator.dto.UserDtos.ProfileResponse;
import com.avi.aiimagegenerator.repository.GeneratedImageRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final GeneratedImageRepository images;

    public UserController(GeneratedImageRepository images) {
        this.images = images;
    }

    @GetMapping("/me")
    ProfileResponse me(@AuthenticationPrincipal User user) {
        return new ProfileResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), images.countByUser(user));
    }
}

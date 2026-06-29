package com.avi.aiimagegenerator.controller;

import com.avi.aiimagegenerator.dto.AdminDtos.AdminStatsResponse;
import com.avi.aiimagegenerator.repository.GeneratedImageRepository;
import com.avi.aiimagegenerator.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository users;
    private final GeneratedImageRepository images;

    public AdminController(UserRepository users, GeneratedImageRepository images) {
        this.users = users;
        this.images = images;
    }

    @GetMapping("/stats")
    AdminStatsResponse stats() {
        return new AdminStatsResponse(users.count(), images.count());
    }
}

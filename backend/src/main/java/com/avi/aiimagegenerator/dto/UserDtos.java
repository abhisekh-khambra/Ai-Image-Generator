package com.avi.aiimagegenerator.dto;

import com.avi.aiimagegenerator.domain.Role;

public class UserDtos {
    public record ProfileResponse(Long id, String name, String email, Role role, long generatedImageCount) {
    }
}

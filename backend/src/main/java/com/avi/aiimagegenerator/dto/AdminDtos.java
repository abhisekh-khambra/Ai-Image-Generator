package com.avi.aiimagegenerator.dto;

public class AdminDtos {
    public record AdminStatsResponse(long totalUsers, long totalGeneratedImages) {
    }
}

package com.avi.aiimagegenerator.dto;

import com.avi.aiimagegenerator.domain.ImageQuality;
import com.avi.aiimagegenerator.domain.ImageStyle;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public class ImageDtos {
    public record GenerateImageRequest(
            @NotBlank @Size(min = 3, max = 1200) String positivePrompt,
            @Size(max = 1200) String negativePrompt,
            @NotNull ImageStyle style,
            @NotBlank @Pattern(regexp = "^(512x512|768x768|1024x1024|1024x768|768x1024)$") String size,
            @NotNull ImageQuality quality
    ) {
    }

    public record GeneratedImageResponse(
            Long id,
            String positivePrompt,
            String negativePrompt,
            ImageStyle style,
            String size,
            ImageQuality quality,
            String imageUrl,
            String provider,
            String metadataJson,
            Instant createdAt
    ) {
    }
}

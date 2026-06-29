package com.avi.aiimagegenerator.controller;

import com.avi.aiimagegenerator.domain.User;
import com.avi.aiimagegenerator.dto.ImageDtos.GenerateImageRequest;
import com.avi.aiimagegenerator.dto.ImageDtos.GeneratedImageResponse;
import com.avi.aiimagegenerator.service.ImageGenerationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/images")
public class ImageController {
    private final ImageGenerationService imageGenerationService;

    public ImageController(ImageGenerationService imageGenerationService) {
        this.imageGenerationService = imageGenerationService;
    }

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    GeneratedImageResponse generate(@AuthenticationPrincipal User user, @Valid @RequestBody GenerateImageRequest request) {
        return imageGenerationService.generate(user, request);
    }

    @PostMapping("/{id}/regenerate")
    @ResponseStatus(HttpStatus.CREATED)
    GeneratedImageResponse regenerate(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return imageGenerationService.regenerate(user, id);
    }

    @GetMapping
    List<GeneratedImageResponse> history(@AuthenticationPrincipal User user) {
        return imageGenerationService.history(user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@AuthenticationPrincipal User user, @PathVariable Long id) {
        imageGenerationService.delete(user, id);
    }
}

package com.avi.aiimagegenerator.service;

import com.avi.aiimagegenerator.config.AppProperties;
import com.avi.aiimagegenerator.domain.GeneratedImage;
import com.avi.aiimagegenerator.domain.User;
import com.avi.aiimagegenerator.dto.ImageDtos.GenerateImageRequest;
import com.avi.aiimagegenerator.dto.ImageDtos.GeneratedImageResponse;
import com.avi.aiimagegenerator.exception.ApiException;
import com.avi.aiimagegenerator.repository.GeneratedImageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ImageGenerationService {
    private final GeneratedImageRepository images;
    private final AppProperties properties;
    private final LocalImageProvider localProvider;
    private final OpenAiImageProvider openAiProvider;

    public ImageGenerationService(
            GeneratedImageRepository images,
            AppProperties properties,
            LocalImageProvider localProvider,
            OpenAiImageProvider openAiProvider
    ) {
        this.images = images;
        this.properties = properties;
        this.localProvider = localProvider;
        this.openAiProvider = openAiProvider;
    }

    @Transactional
    public GeneratedImageResponse generate(User user, GenerateImageRequest request) {
        ImageProvider.ProviderResult result = provider().generate(request);
        GeneratedImage image = new GeneratedImage();
        image.setUser(user);
        image.setPositivePrompt(request.positivePrompt().trim());
        image.setNegativePrompt(request.negativePrompt() == null ? "" : request.negativePrompt().trim());
        image.setStyle(request.style());
        image.setSize(request.size());
        image.setQuality(request.quality());
        image.setImageUrl(result.imageUrl());
        image.setProvider(result.provider());
        image.setMetadataJson(result.metadataJson());
        return toResponse(images.save(image));
    }

    @Transactional
    public GeneratedImageResponse regenerate(User user, Long id) {
        GeneratedImage existing = images.findByIdAndUser(id, user)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Image not found"));
        return generate(user, new GenerateImageRequest(
                existing.getPositivePrompt(),
                existing.getNegativePrompt(),
                existing.getStyle(),
                existing.getSize(),
                existing.getQuality()
        ));
    }

    @Transactional(readOnly = true)
    public List<GeneratedImageResponse> history(User user) {
        return images.findByUserOrderByCreatedAtDesc(user).stream().map(this::toResponse).toList();
    }

    @Transactional
    public void delete(User user, Long id) {
        GeneratedImage image = images.findByIdAndUser(id, user)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Image not found"));
        images.delete(image);
    }

    private ImageProvider provider() {
        return "openai".equalsIgnoreCase(properties.ai().provider()) ? openAiProvider : localProvider;
    }

    private GeneratedImageResponse toResponse(GeneratedImage image) {
        return new GeneratedImageResponse(
                image.getId(),
                image.getPositivePrompt(),
                image.getNegativePrompt(),
                image.getStyle(),
                image.getSize(),
                image.getQuality(),
                image.getImageUrl(),
                image.getProvider(),
                image.getMetadataJson(),
                image.getCreatedAt()
        );
    }
}

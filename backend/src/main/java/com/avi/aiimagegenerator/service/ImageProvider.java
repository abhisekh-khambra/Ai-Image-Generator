package com.avi.aiimagegenerator.service;

import com.avi.aiimagegenerator.dto.ImageDtos.GenerateImageRequest;

public interface ImageProvider {
    ProviderResult generate(GenerateImageRequest request);

    record ProviderResult(String imageUrl, String provider, String metadataJson) {
    }
}

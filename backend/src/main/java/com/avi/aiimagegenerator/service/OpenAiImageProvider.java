package com.avi.aiimagegenerator.service;

import com.avi.aiimagegenerator.config.AppProperties;
import com.avi.aiimagegenerator.domain.ImageQuality;
import com.avi.aiimagegenerator.domain.ImageStyle;
import com.avi.aiimagegenerator.dto.ImageDtos.GenerateImageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class OpenAiImageProvider implements ImageProvider {
    private static final Duration PROVIDER_TIMEOUT = Duration.ofMinutes(2);

    private final AppProperties properties;
    private final WebClient webClient;

    public OpenAiImageProvider(AppProperties properties, WebClient.Builder builder) {
        this.properties = properties;
        this.webClient = builder.baseUrl("https://api.openai.com/v1").build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public ProviderResult generate(GenerateImageRequest request) {
        String apiKey = properties.ai().openai().apiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("OPENAI_API_KEY is required when AI_PROVIDER=openai");
        }
        String model = properties.ai().openai().model();
        String prompt = buildPrompt(request);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model);
        payload.put("prompt", prompt);
        payload.put("size", request.size());
        payload.put("quality", mapQuality(request.quality()));
        payload.put("n", 1);

        Map<String, Object> response = webClient.post()
                .uri("/images/generations")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .onStatus(status -> status.isError(), clientResponse -> clientResponse.bodyToMono(String.class)
                        .defaultIfEmpty("No error body returned")
                        .map(body -> new IllegalStateException("OpenAI image generation failed: " + body)))
                .bodyToMono(Map.class)
                .block(PROVIDER_TIMEOUT);

        if (response == null || !response.containsKey("data")) {
            throw new IllegalStateException("Image provider returned an empty response");
        }
        List<Map<String, Object>> data = (List<Map<String, Object>>) response.get("data");
        if (data.isEmpty()) {
            throw new IllegalStateException("Image provider returned no generated image data");
        }
        byte[] imageBytes = readImageBytes(data.get(0));
        String imageUrl = saveGeneratedImage(imageBytes);
        String metadata = "{\"provider\":\"openai\",\"model\":\"" + escapeJson(model)
                + "\",\"quality\":\"" + mapQuality(request.quality())
                + "\",\"createdAt\":\"" + Instant.now() + "\"}";
        return new ProviderResult(imageUrl, "openai", metadata);
    }

    private byte[] readImageBytes(Map<String, Object> imageData) {
        Object b64 = imageData.get("b64_json");
        if (b64 instanceof String value && !value.isBlank()) {
            return Base64.getDecoder().decode(value);
        }

        Object url = imageData.get("url");
        if (url instanceof String value && !value.isBlank()) {
            byte[] bytes = WebClient.create()
                    .get()
                    .uri(value)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .block(PROVIDER_TIMEOUT);
            if (bytes != null && bytes.length > 0) {
                return bytes;
            }
        }

        throw new IllegalStateException("Image provider response did not include image bytes or a downloadable URL");
    }

    private String saveGeneratedImage(byte[] imageBytes) {
        try {
            Path outputDir = Path.of(properties.uploadDir(), "generated");
            Files.createDirectories(outputDir);
            String fileName = UUID.randomUUID() + ".png";
            Path output = outputDir.resolve(fileName);
            Files.write(output, imageBytes);
            return properties.baseUrl() + "/uploads/generated/" + fileName;
        } catch (IOException ex) {
            throw new IllegalStateException("Could not persist generated image", ex);
        }
    }

    private String buildPrompt(GenerateImageRequest request) {
        String styleInstruction = styleInstruction(request.style());
        StringBuilder prompt = new StringBuilder();
        prompt.append(request.positivePrompt().trim()).append("\n\n");
        prompt.append("Create a high-quality text-to-image result that visually represents the user's subject. ");
        prompt.append(styleInstruction).append(" ");
        prompt.append("Use coherent composition, strong lighting, rich detail, and no text overlays or watermarks. ");
        prompt.append("Resolution target: ").append(request.size()).append(". ");
        prompt.append("Quality target: ").append(request.quality().name().toLowerCase()).append(".");
        if (request.negativePrompt() != null && !request.negativePrompt().isBlank()) {
            prompt.append("\nAvoid: ").append(request.negativePrompt().trim()).append(".");
        }
        return prompt.toString();
    }

    private String styleInstruction(ImageStyle style) {
        return switch (style) {
            case REALISTIC -> "Render it as a realistic photographic image with natural materials and believable scale.";
            case CARTOON -> "Render it as a colorful cartoon illustration with expressive shapes and clean outlines.";
            case ANIME -> "Render it in polished anime style with cinematic color, expressive detail, and clean linework.";
            case THREE_D -> "Render it as a 3D scene with physically plausible materials, depth, and studio-quality lighting.";
            case DIGITAL_ART -> "Render it as detailed digital art with painterly lighting and concept-art polish.";
            case CINEMATIC -> "Render it as a cinematic frame with dramatic lighting, lens depth, and film-grade color.";
            case SKETCH -> "Render it as an intentional sketch with confident strokes, shading, and visible hand-drawn structure.";
            case LANDSCAPE -> "Render it as a wide landscape scene with depth, atmosphere, natural light, and environmental detail.";
            case PORTRAIT -> "Render it as a portrait with a clear subject, expressive face, flattering light, and detailed background.";
            case FANTASY -> "Render it as fantasy art with imaginative worldbuilding, magical atmosphere, and epic detail.";
            case CUSTOM -> "Follow the user's requested custom visual style exactly while preserving prompt fidelity.";
        };
    }

    private String mapQuality(ImageQuality quality) {
        return switch (quality) {
            case STANDARD -> "low";
            case HIGH -> "medium";
            case ULTRA -> "high";
        };
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

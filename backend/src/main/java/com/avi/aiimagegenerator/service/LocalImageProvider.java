package com.avi.aiimagegenerator.service;

import com.avi.aiimagegenerator.config.AppProperties;
import com.avi.aiimagegenerator.domain.ImageStyle;
import com.avi.aiimagegenerator.dto.ImageDtos.GenerateImageRequest;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Component
public class LocalImageProvider implements ImageProvider {
    private final AppProperties properties;

    public LocalImageProvider(AppProperties properties) {
        this.properties = properties;
    }

    @Override
    public ProviderResult generate(GenerateImageRequest request) {
        try {
            int[] dimensions = parseSize(request.size());
            BufferedImage image = new BufferedImage(dimensions[0], dimensions[1], BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color[] palette = palette(request.style(), request.positivePrompt());
            Paint gradient = new GradientPaint(0, 0, palette[0], dimensions[0], dimensions[1], palette[1]);
            graphics.setPaint(gradient);
            graphics.fillRect(0, 0, dimensions[0], dimensions[1]);

            drawPromptScene(graphics, dimensions[0], dimensions[1], palette, request);
            drawPrompt(graphics, dimensions[0], dimensions[1], request);
            graphics.dispose();

            Path outputDir = Path.of(properties.uploadDir(), "generated");
            Files.createDirectories(outputDir);
            String fileName = UUID.randomUUID() + ".png";
            Path output = outputDir.resolve(fileName);
            ImageIO.write(image, "png", output.toFile());
            String url = properties.baseUrl() + "/uploads/generated/" + fileName;
            String metadata = "{\"mode\":\"local-renderer\",\"createdAt\":\"" + Instant.now() + "\"}";
            return new ProviderResult(url, "local-renderer", metadata);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not render local image", ex);
        }
    }

    private int[] parseSize(String size) {
        String[] parts = size.split("x");
        return new int[]{Integer.parseInt(parts[0]), Integer.parseInt(parts[1])};
    }

    private Color[] palette(ImageStyle style, String prompt) {
        byte[] hash = sha(prompt + style.name());
        int shift = Byte.toUnsignedInt(hash[0]) % 50;
        return switch (style) {
            case REALISTIC -> new Color[]{new Color(42 + shift, 82, 92), new Color(210, 172, 113)};
            case CARTOON -> new Color[]{new Color(255, 191, 105), new Color(77, 150, 255 - shift)};
            case ANIME -> new Color[]{new Color(255, 111, 145), new Color(132, 94, 194)};
            case THREE_D -> new Color[]{new Color(35, 56, 118), new Color(64, 224 - shift, 208)};
            case DIGITAL_ART -> new Color[]{new Color(18, 18, 18), new Color(0, 201 - shift, 167)};
            case CINEMATIC -> new Color[]{new Color(18, 24, 38), new Color(237, 125, 58)};
            case SKETCH -> new Color[]{new Color(236, 232, 221), new Color(125, 125, 125)};
            case LANDSCAPE -> new Color[]{new Color(90, 151, 197), new Color(246, 190, 118)};
            case PORTRAIT -> new Color[]{new Color(68, 54, 72), new Color(234, 184, 141)};
            case FANTASY -> new Color[]{new Color(55, 38, 91), new Color(117, 224 - shift, 184)};
            case CUSTOM -> new Color[]{new Color(40 + shift, 52, 88), new Color(215, 105 + shift, 98)};
        };
    }

    private void drawPromptScene(Graphics2D graphics, int width, int height, Color[] palette, GenerateImageRequest request) {
        String prompt = request.positivePrompt().toLowerCase();
        if (request.style() == ImageStyle.PORTRAIT || containsAny(prompt, "portrait", "actor", "person", "face", "character")) {
            drawPortrait(graphics, width, height, palette, request.style());
        } else if (request.style() == ImageStyle.LANDSCAPE || containsAny(prompt, "mountain", "sunrise", "forest", "lake", "landscape", "valley")) {
            drawLandscape(graphics, width, height, palette, prompt);
        } else if (containsAny(prompt, "city", "futuristic", "cyberpunk", "building", "street")) {
            drawCity(graphics, width, height, palette, prompt);
        } else if (request.style() == ImageStyle.FANTASY || containsAny(prompt, "fantasy", "castle", "dragon", "magic", "wizard")) {
            drawFantasy(graphics, width, height, palette);
        } else if (request.style() == ImageStyle.CARTOON || request.style() == ImageStyle.ANIME || containsAny(prompt, "cartoon", "anime")) {
            drawCharacter(graphics, width, height, palette, request.style());
        } else {
            drawAbstractSubject(graphics, width, height, palette, request.style(), prompt);
        }
        applyStyleFinish(graphics, width, height, request.style());
    }

    private void drawLandscape(Graphics2D graphics, int width, int height, Color[] palette, String prompt) {
        graphics.setColor(new Color(255, 205, 105, 220));
        graphics.fillOval(width / 12, height / 10, width / 6, width / 6);

        for (int layer = 0; layer < 4; layer++) {
            int base = height / 2 + layer * height / 10;
            int peakOffset = layer * width / 13;
            int alpha = 210 - layer * 28;
            graphics.setColor(new Color(
                    Math.max(30, palette[0].getRed() - layer * 12),
                    Math.max(45, palette[0].getGreen() - layer * 8),
                    Math.max(55, palette[0].getBlue() - layer * 6),
                    alpha
            ));
            Polygon mountains = new Polygon();
            mountains.addPoint(-width / 5, base);
            mountains.addPoint(width / 5 + peakOffset, height / 4 + layer * 20);
            mountains.addPoint(width / 2 + peakOffset, base);
            mountains.addPoint(width * 3 / 4 + peakOffset, height / 3 + layer * 18);
            mountains.addPoint(width + width / 5, base);
            mountains.addPoint(width + width / 5, height);
            mountains.addPoint(-width / 5, height);
            graphics.fillPolygon(mountains);
        }

        if (prompt.contains("lake") || prompt.contains("river")) {
            graphics.setColor(new Color(115, 190, 216, 180));
            graphics.fillOval(width / 8, height * 68 / 100, width * 3 / 4, height / 7);
        }
    }

    private void drawCity(Graphics2D graphics, int width, int height, Color[] palette, String prompt) {
        int skylineBase = height * 72 / 100;
        for (int i = 0; i < 16; i++) {
            int buildingWidth = width / 18 + (i % 3) * 8;
            int x = i * width / 15 - width / 30;
            int buildingHeight = height / 4 + (i * 47 % (height / 3));
            graphics.setColor(new Color(20 + i * 5 % 40, 28 + i * 7 % 50, 58 + i * 9 % 90, 230));
            graphics.fillRect(x, skylineBase - buildingHeight, buildingWidth, buildingHeight);
            graphics.setColor(prompt.contains("futuristic") ? palette[1].brighter() : new Color(255, 214, 120));
            for (int y = skylineBase - buildingHeight + 18; y < skylineBase - 8; y += 28) {
                graphics.fillRect(x + 8, y, Math.max(4, buildingWidth / 5), 8);
                graphics.fillRect(x + buildingWidth - 16, y, Math.max(4, buildingWidth / 5), 8);
            }
        }
        graphics.setColor(new Color(12, 12, 20, 230));
        graphics.fillRect(0, skylineBase, width, height - skylineBase);
        graphics.setStroke(new BasicStroke(Math.max(3, width / 180f)));
        graphics.setColor(new Color(72, 240, 214, 180));
        graphics.drawLine(width / 2, skylineBase, width / 3, height);
        graphics.drawLine(width / 2, skylineBase, width * 2 / 3, height);
    }

    private void drawPortrait(Graphics2D graphics, int width, int height, Color[] palette, ImageStyle style) {
        int faceSize = Math.min(width, height) / 3;
        int centerX = width / 2;
        int centerY = height / 2 - height / 10;
        graphics.setColor(new Color(42, 31, 45, 190));
        graphics.fillOval(centerX - faceSize / 2 - faceSize / 8, centerY - faceSize / 2 - faceSize / 5, faceSize + faceSize / 4, faceSize + faceSize / 2);
        graphics.setColor(new Color(230, 174, 132));
        graphics.fillOval(centerX - faceSize / 2, centerY - faceSize / 2, faceSize, faceSize);
        graphics.setColor(new Color(35, 30, 35));
        graphics.fillOval(centerX - faceSize / 5, centerY - faceSize / 12, faceSize / 10, faceSize / 10);
        graphics.fillOval(centerX + faceSize / 8, centerY - faceSize / 12, faceSize / 10, faceSize / 10);
        graphics.setStroke(new BasicStroke(4f));
        graphics.drawArc(centerX - faceSize / 7, centerY + faceSize / 10, faceSize / 3, faceSize / 7, 200, 140);
        graphics.setColor(new Color(palette[1].getRed(), palette[1].getGreen(), palette[1].getBlue(), 170));
        graphics.fill(new RoundRectangle2D.Double(centerX - faceSize * 0.75, centerY + faceSize * 0.48, faceSize * 1.5, faceSize, 40, 40));
        if (style == ImageStyle.CINEMATIC || style == ImageStyle.PORTRAIT) {
            graphics.setColor(new Color(255, 230, 184, 80));
            graphics.fillOval(centerX - faceSize, centerY - faceSize, faceSize * 2, faceSize * 2);
        }
    }

    private void drawFantasy(Graphics2D graphics, int width, int height, Color[] palette) {
        graphics.setColor(new Color(232, 216, 255, 170));
        for (int i = 0; i < 34; i++) {
            int x = (i * 97) % width;
            int y = (i * 53) % (height * 65 / 100);
            graphics.fillOval(x, y, 5 + i % 9, 5 + i % 9);
        }
        graphics.setColor(new Color(52, 38, 72, 240));
        int base = height * 72 / 100;
        graphics.fillRect(width / 3, height / 3, width / 3, base - height / 3);
        graphics.fillRect(width / 4, height / 2, width / 9, base - height / 2);
        graphics.fillRect(width * 2 / 3, height / 2, width / 9, base - height / 2);
        graphics.setColor(palette[1].brighter());
        Polygon roof = new Polygon();
        roof.addPoint(width / 3, height / 3);
        roof.addPoint(width / 2, height / 6);
        roof.addPoint(width * 2 / 3, height / 3);
        graphics.fillPolygon(roof);
        graphics.setColor(new Color(95, 245, 188, 150));
        graphics.fillArc(width / 12, height / 5, width / 3, height / 3, 300, 85);
    }

    private void drawCharacter(Graphics2D graphics, int width, int height, Color[] palette, ImageStyle style) {
        int size = Math.min(width, height) / 3;
        int x = width / 2 - size / 2;
        int y = height / 3 - size / 4;
        graphics.setColor(palette[1].brighter());
        graphics.fillOval(x - size / 4, y + size / 3, size / 2, size / 2);
        graphics.fillOval(x + size * 3 / 4, y + size / 3, size / 2, size / 2);
        graphics.setColor(style == ImageStyle.ANIME ? new Color(255, 226, 206) : new Color(255, 210, 122));
        graphics.fillOval(x, y, size, size);
        graphics.setColor(new Color(32, 32, 42));
        graphics.fillOval(x + size / 4, y + size / 3, size / 7, size / 5);
        graphics.fillOval(x + size * 5 / 8, y + size / 3, size / 7, size / 5);
        graphics.setStroke(new BasicStroke(5f));
        graphics.drawArc(x + size / 3, y + size / 2, size / 3, size / 4, 200, 140);
    }

    private void drawAbstractSubject(Graphics2D graphics, int width, int height, Color[] palette, ImageStyle style, String prompt) {
        graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.38f));
        graphics.setColor(palette[1].brighter());
        byte[] hash = sha(prompt + style.name());
        for (int i = 0; i < 12; i++) {
            int x = Byte.toUnsignedInt(hash[i % hash.length]) * width / 255 - width / 8;
            int y = Byte.toUnsignedInt(hash[(i + 7) % hash.length]) * height / 255 - height / 8;
            int size = Math.max(width, height) / (5 + i % 4);
            if (style == ImageStyle.SKETCH) {
                graphics.setStroke(new BasicStroke(3f));
                graphics.drawOval(x, y, size, size / 2);
            } else if (style == ImageStyle.THREE_D) {
                graphics.fill(new RoundRectangle2D.Double(x, y, size, size, 42, 42));
            } else {
                graphics.fillOval(x, y, size, size);
            }
        }
        graphics.setComposite(AlphaComposite.SrcOver);
    }

    private void applyStyleFinish(Graphics2D graphics, int width, int height, ImageStyle style) {
        if (style == ImageStyle.SKETCH) {
            graphics.setColor(new Color(30, 30, 30, 80));
            graphics.setStroke(new BasicStroke(2f));
            for (int i = 0; i < 18; i++) {
                int y = i * height / 18;
                graphics.drawLine(0, y, width, y + height / 20);
            }
        }
        if (style == ImageStyle.CINEMATIC) {
            graphics.setColor(new Color(0, 0, 0, 160));
            graphics.fillRect(0, 0, width, height / 12);
            graphics.fillRect(0, height - height / 12, width, height / 12);
        }
    }

    private boolean containsAny(String value, String... terms) {
        for (String term : terms) {
            if (value.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private void drawPrompt(Graphics2D graphics, int width, int height, GenerateImageRequest request) {
        int panelHeight = Math.max(170, height / 4);
        graphics.setColor(new Color(0, 0, 0, 145));
        graphics.fillRoundRect(40, height - panelHeight - 40, width - 80, panelHeight, 34, 34);

        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(28, width / 28)));
        drawWrapped(graphics, request.positivePrompt(), 72, height - panelHeight + 28, width - 144, 48, 3);

        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, Math.max(18, width / 48)));
        String meta = request.style().name().replace('_', ' ') + " | " + request.quality() + " | " + request.size();
        graphics.drawString(meta, 72, height - 78);
    }

    private void drawWrapped(Graphics2D graphics, String text, int x, int y, int maxWidth, int lineHeight, int maxLines) {
        FontMetrics metrics = graphics.getFontMetrics();
        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();
        int lines = 0;
        for (String word : words) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (metrics.stringWidth(candidate) > maxWidth && !line.isEmpty()) {
                graphics.drawString(line.toString(), x, y + lines * lineHeight);
                line = new StringBuilder(word);
                lines++;
                if (lines == maxLines) {
                    return;
                }
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (!line.isEmpty() && lines < maxLines) {
            graphics.drawString(line.toString(), x, y + lines * lineHeight);
        }
    }

    private byte[] sha(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes());
        } catch (NoSuchAlgorithmException ex) {
            return HexFormat.of().parseHex("00112233445566778899aabbccddeeff");
        }
    }
}

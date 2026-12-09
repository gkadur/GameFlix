package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class GameImageStorageService {

    private final Path uploadFolder =
            Path.of("uploads").toAbsolutePath().normalize();

    public String saveImage(MultipartFile image) throws IOException {

        if (image == null || image.isEmpty()) {
            return null;
        }

        if (image.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("Image must be 5 MB or smaller.");
        }

        String contentType = image.getContentType();
        String extension;

        if ("image/jpeg".equals(contentType)) {
            extension = ".jpg";
        } else if ("image/png".equals(contentType)) {
            extension = ".png";
        } else if ("image/webp".equals(contentType)) {
            extension = ".webp";
        } else if ("image/gif".equals(contentType)) {
            extension = ".gif";
        } else {
            throw new IllegalArgumentException(
                    "Please upload a JPG, PNG, WEBP, or GIF image."
            );
        }

        Files.createDirectories(uploadFolder);

        String fileName = UUID.randomUUID() + extension;
        Path destination = uploadFolder.resolve(fileName).normalize();

        if (!destination.startsWith(uploadFolder)) {
            throw new IllegalArgumentException("Invalid file name.");
        }

        Files.copy(image.getInputStream(), destination);

        return "/uploads/" + fileName;
    }

    public void deleteImage(String imageUrl) throws IOException {

        if (imageUrl == null || !imageUrl.startsWith("/uploads/")) {
            return;
        }

        String fileName = imageUrl.substring("/uploads/".length());

        // Only delete files with a simple filename.
        if (fileName.contains("/") || fileName.contains("\\")) {
            return;
        }

        Path file = uploadFolder.resolve(fileName).normalize();

        if (file.startsWith(uploadFolder)) {
            Files.deleteIfExists(file);
        }
    }
}
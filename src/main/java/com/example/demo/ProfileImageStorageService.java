
package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class ProfileImageStorageService {

    private final Path uploadDirectory =
            Path.of("uploads", "profiles").toAbsolutePath().normalize();

    public String saveImage(MultipartFile image) throws IOException {

        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Please choose an image.");
        }

        if (image.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("Image must be 5MB or smaller.");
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
                    "Only JPG, PNG, WEBP, and GIF images are allowed."
            );
        }

        Files.createDirectories(uploadDirectory);

        String fileName = UUID.randomUUID() + extension;
        Path destination = uploadDirectory.resolve(fileName);

        Files.copy(image.getInputStream(), destination);

        return "/uploads/profiles/" + fileName;
    }
}

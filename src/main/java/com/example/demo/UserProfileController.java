
package com.example.demo;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class UserProfileController {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final ProfileImageStorageService imageStorageService;

    public UserProfileController(
            UserRepository userRepository,
            UserProfileRepository profileRepository,
            ProfileImageStorageService imageStorageService) {

        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.imageStorageService = imageStorageService;
    }

    @GetMapping
    public ResponseEntity<?> getProfile(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        UserProfile profile = profileRepository
                .findByUserId(user.getId())
                .orElse(null);

        if (profile == null) {
            profile = new UserProfile();
            profile.setUser(user);
            profile.setDisplayName(user.getUsername());
            profile = profileRepository.save(profile);
        }

        return ResponseEntity.ok(Map.of(
                "profileId", profile.getProfileId(),
                "username", user.getUsername(),
                "displayName", profile.getDisplayName() == null
                        ? "" : profile.getDisplayName(),
                "bio", profile.getBio() == null
                        ? "" : profile.getBio(),
                "profileImageUrl", profile.getProfileImageUrl() == null
                        ? "" : profile.getProfileImageUrl(),
                "updatedAt", profile.getUpdatedAt()
        ));
    }

    // Update profile using JSON
    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateProfile(
            Authentication authentication,
            @RequestBody Map<String, String> updates) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        UserProfile profile = profileRepository
                .findByUserId(user.getId())
                .orElse(null);

        if (profile == null) {
            profile = new UserProfile();
            profile.setUser(user);
            profile.setDisplayName(user.getUsername());
        }

        String displayName = updates.get("displayName");
        String bio = updates.get("bio");
        String imageUrl = updates.get("profileImageUrl");

        if (displayName != null) {
            if (displayName.isBlank() || displayName.length() > 100) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid display name."));
            }

            profile.setDisplayName(displayName.trim());
        }

        if (bio != null) {
            if (bio.length() > 500) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Bio is too long."));
            }

            profile.setBio(bio);
        }

        if (imageUrl != null) {
            if (imageUrl.length() > 500) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Image URL is too long."));
            }

            profile.setProfileImageUrl(imageUrl);
        }

        profile.setUpdatedAt(LocalDateTime.now());

        UserProfile savedProfile = profileRepository.save(profile);

        return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully.",
                "profileId", savedProfile.getProfileId(),
                "displayName", savedProfile.getDisplayName() == null
                        ? "" : savedProfile.getDisplayName(),
                "bio", savedProfile.getBio() == null
                        ? "" : savedProfile.getBio(),
                "profileImageUrl", savedProfile.getProfileImageUrl() == null
                        ? "" : savedProfile.getProfileImageUrl(),
                "updatedAt", savedProfile.getUpdatedAt()
        ));
    }

    // Update profile using an uploaded image
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateProfileWithImage(
            Authentication authentication,
            @RequestParam(required = false) String displayName,
            @RequestParam(required = false) String bio,
            @RequestParam(required = false) MultipartFile image) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        UserProfile profile = profileRepository
                .findByUserId(user.getId())
                .orElse(null);

        if (profile == null) {
            profile = new UserProfile();
            profile.setUser(user);
            profile.setDisplayName(user.getUsername());
        }

        if (displayName != null) {
            if (displayName.isBlank() || displayName.length() > 100) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid display name."));
            }

            profile.setDisplayName(displayName.trim());
        }

        if (bio != null) {
            if (bio.length() > 500) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Bio is too long."));
            }

            profile.setBio(bio);
        }

        if (image != null && !image.isEmpty()) {
            try {
                String imageUrl = imageStorageService.saveImage(image);
                profile.setProfileImageUrl(imageUrl);

            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", e.getMessage()));

            } catch (IOException e) {
                return ResponseEntity.internalServerError()
                        .body(Map.of(
                                "error",
                                "Could not save profile image."
                        ));
            }
        }

        profile.setUpdatedAt(LocalDateTime.now());

        UserProfile savedProfile = profileRepository.save(profile);

        return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully.",
                "profileId", savedProfile.getProfileId(),
                "displayName", savedProfile.getDisplayName() == null
                        ? "" : savedProfile.getDisplayName(),
                "bio", savedProfile.getBio() == null
                        ? "" : savedProfile.getBio(),
                "profileImageUrl", savedProfile.getProfileImageUrl() == null
                        ? "" : savedProfile.getProfileImageUrl(),
                "updatedAt", savedProfile.getUpdatedAt()
        ));
    }
}

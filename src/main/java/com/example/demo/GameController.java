
package com.example.demo;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameRepository gameRepository;
    private final GameImageStorageService imageStorageService;

    public GameController(
            GameRepository gameRepository,
            GameImageStorageService imageStorageService) {
        this.gameRepository = gameRepository;
        this.imageStorageService = imageStorageService;
    }

    // View all games
    @GetMapping
    public ResponseEntity<?> getAllGames() {
        return ResponseEntity.ok(gameRepository.findAll());
    }

    // View one game
    @GetMapping("/{gameId}")
    public ResponseEntity<?> getGame(@PathVariable Long gameId) {
        return gameRepository.findById(gameId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Add a game with an optional cover image
    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> addGame(
            @RequestParam String title,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) MultipartFile image) {

        if (title == null || title.isBlank() || title.length() > 150) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid game title."));
        }

        try {
            Game game = new Game();
            game.setTitle(title.trim());
            game.setGenre(genre);
            game.setDescription(description);

            if (image != null && !image.isEmpty()) {
                String imageUrl = imageStorageService.saveImage(image);
                game.setImageUrl(imageUrl);
            }

            Game savedGame = gameRepository.save(game);

            return ResponseEntity.ok(savedGame);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Could not save the game image."));
        }
    }

    // Edit an existing game
    @PutMapping(
            value = "/{gameId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> updateGame(
            @PathVariable Long gameId,
            @RequestParam String title,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) MultipartFile image) {

        if (title == null || title.isBlank() || title.length() > 150) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid game title."));
        }

        return gameRepository.findById(gameId).map(game -> {
            try {
                game.setTitle(title.trim());
                game.setGenre(genre);
                game.setDescription(description);

                if (image != null && !image.isEmpty()) {
                    String imageUrl = imageStorageService.saveImage(image);
                    game.setImageUrl(imageUrl);
                }

                Game updatedGame = gameRepository.save(game);
                return ResponseEntity.ok(updatedGame);

            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", e.getMessage()));
            } catch (IOException e) {
                return ResponseEntity.internalServerError()
                        .body(Map.of("error", "Could not save the game image."));
            }
        }).orElse(ResponseEntity.notFound().build());
    }

    // Delete a game
    @DeleteMapping("/{gameId}")
    public ResponseEntity<?> deleteGame(@PathVariable Long gameId) {

        if (!gameRepository.existsById(gameId)) {
            return ResponseEntity.notFound().build();
        }

        gameRepository.deleteById(gameId);
        return ResponseEntity.noContent().build();
    }
}

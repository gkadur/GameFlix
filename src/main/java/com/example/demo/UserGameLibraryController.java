package com.example.demo;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/library")
public class UserGameLibraryController {

    private final UserGameLibraryRepository libraryRepository;
    private final UserRepository userRepository;
    private final GameRepository gameRepository;

    public UserGameLibraryController(
            UserGameLibraryRepository libraryRepository,
            UserRepository userRepository,
            GameRepository gameRepository) {
        this.libraryRepository = libraryRepository;
        this.userRepository = userRepository;
        this.gameRepository = gameRepository;
    }

    // Get the current user's library
    @GetMapping
    public ResponseEntity<?> getLibrary(Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", "User not found."));
        }

        List<Game> games = libraryRepository.findByUser_Id(user.getId())
                .stream()
                .map(UserGameLibrary::getGame)
                .toList();

        return ResponseEntity.ok(games);
    }

    // Add a game to the current user's library
    @PostMapping("/{gameId}")
    public ResponseEntity<?> addToLibrary(
            @PathVariable Long gameId,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", "User not found."));
        }

        Game game = gameRepository.findById(gameId)
                .orElse(null);

        if (game == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", "Game not found."));
        }

        if (libraryRepository.existsByUser_IdAndGame_GameId(
                user.getId(), gameId)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Game is already in your library."));
        }

        UserGameLibrary entry = new UserGameLibrary();
        entry.setUser(user);
        entry.setGame(game);

        libraryRepository.save(entry);

        return ResponseEntity.ok(
                Map.of("message", "Game added to your library.")
        );
    }

    // Remove a game from the current user's library
    @DeleteMapping("/{gameId}")
    public ResponseEntity<?> removeFromLibrary(
            @PathVariable Long gameId,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", "User not found."));
        }

        if (!libraryRepository.existsByUser_IdAndGame_GameId(
                user.getId(), gameId)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Game is not in your library."));
        }

        libraryRepository.deleteByUser_IdAndGame_GameId(
                user.getId(), gameId);

        return ResponseEntity.ok(
                Map.of("message", "Game removed from your library.")
        );
    }
}
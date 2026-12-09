
package com.example.demo;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/history")
public class GameHistoryController {

    private final UserRepository userRepository;
    private final GameHistoryRepository historyRepository;
    private final GameRepository gameRepository;

    public GameHistoryController(
            UserRepository userRepository,
            GameHistoryRepository historyRepository,
            GameRepository gameRepository) {
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
        this.gameRepository = gameRepository;
    }

    // Add a new game session
    @PostMapping
    public ResponseEntity<?> addHistory(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {

        User user = userRepository.findByEmail(authentication.getName()).orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        if (!(request.get("gameId") instanceof Number) ||
                !(request.get("durationMinutes") instanceof Number) ||
                !(request.get("date") instanceof String)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Game, duration, and date are required."));
        }

        Long gameId = ((Number) request.get("gameId")).longValue();
        Long durationMinutes = ((Number) request.get("durationMinutes")).longValue();
        String date = (String) request.get("date");

        if (gameId <= 0 || durationMinutes <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid game ID or duration."));
        }

        Game game = gameRepository.findById(gameId).orElse(null);

        if (game == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Game not found."));
        }

        LocalDate sessionDate;

        try {
            sessionDate = LocalDate.parse(date);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid date. Use YYYY-MM-DD."));
        }

        GameHistory history = new GameHistory();
        history.setUser(user);
        history.setGameId(gameId);
        history.setDurationMinutes(durationMinutes);
        history.setLastPlayed(sessionDate.atStartOfDay());

        GameHistory saved = historyRepository.save(history);

        return ResponseEntity.ok(createHistoryResponse(saved));
    }

    // Get all sessions for the logged-in user
    @GetMapping
    public ResponseEntity<?> getHistory(Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName()).orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        List<Map<String, Object>> results = historyRepository
                .findByUser_Id(user.getId())
                .stream()
                .map(this::createHistoryResponse)
                .toList();

        return ResponseEntity.ok(results);
    }

    // Get all sessions for one game
    @GetMapping("/{gameId}")
    public ResponseEntity<?> getGameHistory(
            Authentication authentication,
            @PathVariable Long gameId) {

        User user = userRepository.findByEmail(authentication.getName()).orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        List<Map<String, Object>> results = historyRepository
                .findByUser_IdAndGameIdOrderByLastPlayedDesc(user.getId(), gameId)
                .stream()
                .map(this::createHistoryResponse)
                .toList();

        return ResponseEntity.ok(results);
    }

    // Calculate total play time for each game
    @GetMapping("/totals")
    public ResponseEntity<?> getPlayTimeTotals(Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName()).orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Map<Long, Long> totals = historyRepository.findByUser_Id(user.getId())
                .stream()
                .collect(Collectors.groupingBy(
                        GameHistory::getGameId,
                        Collectors.summingLong(GameHistory::getDurationMinutes)
                ));

        List<Map<String, Object>> results = totals.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("gameId", entry.getKey());
                    result.put("totalMinutes", entry.getValue());
                    result.put("totalHours", entry.getValue() / 60.0);
                    return result;
                })
                .toList();

        return ResponseEntity.ok(results);
    }

    // Include game information with each session
    private Map<String, Object> createHistoryResponse(GameHistory history) {

        Game game = gameRepository.findById(history.getGameId()).orElse(null);

        Map<String, Object> result = new HashMap<>();

        result.put("historyId", history.getHistoryId());
        result.put("gameId", history.getGameId());
        result.put("gameTitle", game == null ? "Unknown Game" : game.getTitle());
        result.put("imageUrl", game == null || game.getImageUrl() == null
                ? "" : game.getImageUrl());
        result.put("lastPlayed", history.getLastPlayed());
        result.put("durationMinutes", history.getDurationMinutes());

        return result;
    }
}

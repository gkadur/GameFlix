
package com.example.demo;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;
    private final GameRepository gameRepository;

    public RatingController(
            RatingRepository ratingRepository,
            UserRepository userRepository,
            GameRepository gameRepository) {

        this.ratingRepository = ratingRepository;
        this.userRepository = userRepository;
        this.gameRepository = gameRepository;
    }

    // Check whether a rating is valid
    private boolean isValidRating(BigDecimal score) {

        return score != null
                && score.compareTo(new BigDecimal("0.5")) >= 0
                && score.compareTo(new BigDecimal("5.0")) <= 0
                && score.remainder(new BigDecimal("0.5"))
                .compareTo(BigDecimal.ZERO) == 0;
    }

    // Submit a rating and optional review
    @PostMapping
    public ResponseEntity<?> addRating(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        if (!(request.get("gameId") instanceof Number)
                || !(request.get("rating") instanceof Number)) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error",
                            "Game ID and rating are required."));
        }

        Long gameId = ((Number) request.get("gameId")).longValue();

        BigDecimal score = new BigDecimal(
                request.get("rating").toString());

        if (!isValidRating(score)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error",
                            "Rating must be between 0.5 and 5, in half-star increments."));
        }

        String review = request.get("review") instanceof String
                ? (String) request.get("review") : "";

        if (review.length() > 1000) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Review is too long."));
        }

        Game game = gameRepository.findById(gameId).orElse(null);

        if (game == null) {
            return ResponseEntity.notFound().build();
        }

        if (ratingRepository.findByUser_IdAndGame_GameId(
                user.getId(), gameId).isPresent()) {

            return ResponseEntity.status(409)
                    .body(Map.of("error",
                            "You have already rated this game."));
        }

        Rating rating = new Rating();
        rating.setUser(user);
        rating.setGame(game);
        rating.setRating(score);
        rating.setReview(review);

        if (request.get("publicStatus") instanceof Boolean) {
            rating.setPublicStatus((Boolean) request.get("publicStatus"));
        }

        Rating saved = ratingRepository.save(rating);

        return ResponseEntity.ok(buildRatingResponse(saved));
    }

    // View public ratings for a game
    @GetMapping("/game/{gameId}")
    public ResponseEntity<?> getGameRatings(
            @PathVariable Long gameId) {

        if (!gameRepository.existsById(gameId)) {
            return ResponseEntity.notFound().build();
        }

        List<Map<String, Object>> results = ratingRepository
                .findByGame_GameIdAndPublicStatusTrueOrderByUpdatedAtDesc(gameId)
                .stream()
                .map(this::buildRatingResponse)
                .toList();

        return ResponseEntity.ok(results);
    }

    // View your own rating for a game, whether public or private
    @GetMapping("/my/game/{gameId}")
    public ResponseEntity<?> getMyGameRating(
            Authentication authentication,
            @PathVariable Long gameId) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Rating rating = ratingRepository
                .findByUser_IdAndGame_GameId(user.getId(), gameId)
                .orElse(null);

        if (rating == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(buildRatingResponse(rating));
    }

    // Edit your own rating
    @PutMapping("/{ratingId}")
    public ResponseEntity<?> updateRating(
            Authentication authentication,
            @PathVariable Long ratingId,
            @RequestBody Map<String, Object> request) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Rating rating = ratingRepository
                .findByRatingIdAndUser_Id(ratingId, user.getId())
                .orElse(null);

        if (rating == null) {
            return ResponseEntity.notFound().build();
        }

        if (request.get("rating") instanceof Number) {

            BigDecimal score = new BigDecimal(
                    request.get("rating").toString());

            if (!isValidRating(score)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error",
                                "Rating must be between 0.5 and 5, in half-star increments."));
            }

            rating.setRating(score);
        }

        if (request.get("review") instanceof String) {

            String review = (String) request.get("review");

            if (review.length() > 1000) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Review is too long."));
            }

            rating.setReview(review);
        }

        if (request.get("publicStatus") instanceof Boolean) {
            rating.setPublicStatus((Boolean) request.get("publicStatus"));
        }

        rating.setUpdatedAt(LocalDateTime.now());

        Rating saved = ratingRepository.save(rating);

        return ResponseEntity.ok(buildRatingResponse(saved));
    }

    // Delete your own rating
    @DeleteMapping("/{ratingId}")
    public ResponseEntity<?> deleteRating(
            Authentication authentication,
            @PathVariable Long ratingId) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Rating rating = ratingRepository
                .findByRatingIdAndUser_Id(ratingId, user.getId())
                .orElse(null);

        if (rating == null) {
            return ResponseEntity.notFound().build();
        }

        ratingRepository.delete(rating);

        return ResponseEntity.ok(
                Map.of("message", "Rating deleted successfully."));
    }

    // Format rating information returned to the webpage
    private Map<String, Object> buildRatingResponse(Rating rating) {

        Map<String, Object> response = new HashMap<>();

        response.put("ratingId", rating.getRatingId());
        response.put("gameId", rating.getGame().getGameId());
        response.put("username", rating.getUser().getUsername());
        response.put("rating", rating.getRating());
        response.put("review",
                rating.getReview() == null ? "" : rating.getReview());
        response.put("publicStatus", rating.getPublicStatus());
        response.put("createdAt", rating.getCreatedAt());
        response.put("updatedAt", rating.getUpdatedAt());

        return response;
    }
}

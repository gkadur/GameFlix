
package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
@Transactional
class RatingControllerTest {

    @Autowired
    private RatingController ratingController;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GameRepository gameRepository;

    @Test
    void addRating_ShouldSaveValidHalfStarRating() {

        User user = userRepository.findByEmail("testuser123@example.com")
                .orElseThrow();

        Game game = gameRepository.findById(1L)
                .orElseThrow();

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(user.getEmail());

        ratingRepository.findByUser_IdAndGame_GameId(
                user.getId(), game.getGameId()
        ).ifPresent(ratingRepository::delete);

        Map<String, Object> request = Map.of(
                "gameId", game.getGameId(),
                "rating", 4.5,
                "review", "Integration test review",
                "publicStatus", true
        );

        ResponseEntity<?> response =
                ratingController.addRating(authentication, request);

        assertEquals(200, response.getStatusCode().value());

        assertTrue(ratingRepository.findByUser_IdAndGame_GameId(
                user.getId(), game.getGameId()
        ).isPresent());
    }

    @Test
    void addRating_ShouldRejectInvalidRating() {

        User user = userRepository.findByEmail("testuser123@example.com")
                .orElseThrow();

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(user.getEmail());

        Map<String, Object> request = Map.of(
                "gameId", 1,
                "rating", 4.3
        );

        ResponseEntity<?> response =
                ratingController.addRating(authentication, request);

        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void addRating_ShouldRejectDuplicateRating() {

        User user = userRepository.findByEmail("testuser123@example.com")
                .orElseThrow();

        Game game = gameRepository.findById(1L)
                .orElseThrow();

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(user.getEmail());

        ratingRepository.findByUser_IdAndGame_GameId(
                user.getId(), game.getGameId()
        ).ifPresent(ratingRepository::delete);

        Map<String, Object> request = Map.of(
                "gameId", game.getGameId(),
                "rating", 5.0
        );

        ratingController.addRating(authentication, request);

        ResponseEntity<?> response =
                ratingController.addRating(authentication, request);

        assertEquals(409, response.getStatusCode().value());
    }

    @Test
    void addRating_ShouldRejectReviewOver1000Characters() {

        User user = userRepository.findByEmail("testuser123@example.com")
                .orElseThrow();

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(user.getEmail());

        String longReview = "a".repeat(1001);

        Map<String, Object> request = Map.of(
                "gameId", 1,
                "rating", 4.5,
                "review", longReview
        );

        ResponseEntity<?> response =
                ratingController.addRating(authentication, request);

        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void getMyGameRating_ShouldReturnNoContentWhenNoRatingExists() {

        User user = userRepository.findByEmail("testuser123@example.com")
                .orElseThrow();

        Game game = gameRepository.findById(1L)
                .orElseThrow();

        ratingRepository.findByUser_IdAndGame_GameId(
                user.getId(), game.getGameId()
        ).ifPresent(ratingRepository::delete);

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(user.getEmail());

        ResponseEntity<?> response =
                ratingController.getMyGameRating(
                        authentication, game.getGameId()
                );

        assertEquals(204, response.getStatusCode().value());
    }
}

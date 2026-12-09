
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
class GameHistoryControllerTest {

    @Autowired
    private GameHistoryController historyController;

    @Autowired
    private GameHistoryRepository historyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GameRepository gameRepository;

    @Test
    void addHistory_ShouldSaveSession() {

        User user = userRepository.findByEmail("testuser123@example.com")
                .orElseThrow();

        Game game = gameRepository.findById(1L)
                .orElseThrow();

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(user.getEmail());

        Map<String, Object> request = Map.of(
                "gameId", game.getGameId(),
                "durationMinutes", 90,
                "date", "2026-12-08"
        );

        ResponseEntity<?> response =
                historyController.addHistory(authentication, request);

        assertEquals(200, response.getStatusCode().value());

        assertFalse(historyRepository.findByUser_Id(user.getId()).isEmpty());
    }

    @Test
    void addHistory_ShouldRejectInvalidDuration() {

        User user = userRepository.findByEmail("testuser123@example.com")
                .orElseThrow();

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(user.getEmail());

        Map<String, Object> request = Map.of(
                "gameId", 1,
                "durationMinutes", 0,
                "date", "2026-12-08"
        );

        ResponseEntity<?> response =
                historyController.addHistory(authentication, request);

        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void addHistory_ShouldRejectInvalidDate() {

        User user = userRepository.findByEmail("testuser123@example.com")
                .orElseThrow();

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(user.getEmail());

        Map<String, Object> request = Map.of(
                "gameId", 1,
                "durationMinutes", 60,
                "date", "not-a-date"
        );

        ResponseEntity<?> response =
                historyController.addHistory(authentication, request);

        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void addHistory_ShouldRejectMissingInformation() {

        User user = userRepository.findByEmail("testuser123@example.com")
                .orElseThrow();

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(user.getEmail());

        Map<String, Object> request = Map.of(
                "gameId", 1,
                "durationMinutes", 60
        );

        ResponseEntity<?> response =
                historyController.addHistory(authentication, request);

        assertEquals(400, response.getStatusCode().value());
    }
}

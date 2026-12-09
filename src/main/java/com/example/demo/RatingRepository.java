
package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    List<Rating> findByGame_GameIdAndPublicStatusTrueOrderByUpdatedAtDesc(
            Long gameId);

    Optional<Rating> findByRatingIdAndUser_Id(
            Long ratingId, Long userId);

    Optional<Rating> findByUser_IdAndGame_GameId(
            Long userId, Long gameId);
}

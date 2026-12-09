
package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameHistoryRepository extends JpaRepository<GameHistory, Long> {

    List<GameHistory> findByUser_Id(Long userId);

    List<GameHistory> findByUser_IdAndGameIdOrderByLastPlayedDesc(Long userId, Long gameId);
}

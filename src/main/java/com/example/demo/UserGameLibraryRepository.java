package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface UserGameLibraryRepository
        extends JpaRepository<UserGameLibrary, Long> {

    List<UserGameLibrary> findByUser_Id(Long userId);

    boolean existsByUser_IdAndGame_GameId(Long userId, Long gameId);

    @Transactional
    void deleteByUser_IdAndGame_GameId(Long userId, Long gameId);
}
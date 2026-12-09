package com.example.demo;

import jakarta.persistence.*;

@Entity
@Table(
        name = "user_game_library",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_game",
                        columnNames = {"user_id", "game_id"}
                )
        }
)
public class UserGameLibrary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    public UserGameLibrary() {
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }
}
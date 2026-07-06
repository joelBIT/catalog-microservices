package eu.joel_rollny.game_service.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "FAVOURITES")
public class Favourite {

    public Favourite() {}

    @Id
    @GeneratedValue
    public Long id;

    public Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    public Game game;

    @Column(
            updatable = false,
            nullable = false
    )
    private LocalDateTime created;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    @Override
    public String toString() {
        return String.format("Favourite[User with ID %S has favourite %S]", userId, game.getTitle());
    }

    @PrePersist
    public void onSave() {
        this.created = LocalDateTime.now();
    }
}

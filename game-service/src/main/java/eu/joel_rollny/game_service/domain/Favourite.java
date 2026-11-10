package eu.joel_rollny.game_service.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "FAVOURITES",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "game_id"}))
public class Favourite {

    public Favourite() {}

    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "user_id", nullable = false)
    private long userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Column(updatable = false, nullable = false)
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
        return String.format("Favourite[%s: user %s]", id, userId);
    }

    @PrePersist
    public void onSave() {
        this.created = LocalDateTime.now();
    }
}

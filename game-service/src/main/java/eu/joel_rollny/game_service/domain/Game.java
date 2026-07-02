package eu.joel_rollny.game_service.domain;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "GAMES")
public class Game {

    public Game() {}

    public Game(Long id, String title, int players, String publisher, String developer, String cover, boolean rom, String description, GameCategory category, LocalDate releaseDate) {
        this.id = id;
        this.title = title;
        this.players = players;
        this.publisher = publisher;
        this.developer = developer;
        this.cover = cover;
        this.rom = rom;
        this.description = description;
        this.category = category;
        this.releaseDate = releaseDate;
    }

    @Id
    private Long id;    // Is assigned manually due to existing data being migrated and no new games will be added in the future. Thus, games already have given IDs and should not get new ones in this database.

    @Column(unique = true)
    private String title;

    private int players;
    private String publisher;
    private String developer;
    private String cover;
    private boolean rom;

    @Lob
    private String description;

    @Enumerated(EnumType.STRING)
    private GameCategory category;

    private LocalDate releaseDate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getPlayers() {
        return players;
    }

    public void setPlayers(int players) {
        this.players = players;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getDeveloper() {
        return developer;
    }

    public void setDeveloper(String developer) {
        this.developer = developer;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public boolean hasRom() {
        return rom;
    }

    public void setRom(boolean rom) {
        this.rom = rom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public GameCategory getCategory() {
        return category;
    }

    public void setCategory(GameCategory category) {
        this.category = category;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }
}
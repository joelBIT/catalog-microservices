package eu.joel_rollny.game_service.domain;

import jakarta.persistence.*;

import java.util.Set;

/**
 * A company may be a developer, publisher, or both.
 */
@Entity
@Table(name = "COMPANIES")
public class Company {

    public Company() {}

    public Company(String name, Set<Game> developedGames, Set<Game> publishedGames) {
        this.name = name;
        this.developedGames = developedGames;
        this.publishedGames = publishedGames;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(unique = true)
    private String name;

    @OneToMany(mappedBy="publisher", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Column(name = "published_games")
    private Set<Game> publishedGames;

    @OneToMany(mappedBy="developer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Column(name = "developed_games")
    private Set<Game> developedGames;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<Game> getPublishedGames() {
        return publishedGames;
    }

    public void setPublishedGames(Set<Game> publishedGames) {
        this.publishedGames = publishedGames;
    }

    public Set<Game> getDevelopedGames() {
        return developedGames;
    }

    public void setDevelopedGames(Set<Game> developedGames) {
        this.developedGames = developedGames;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}

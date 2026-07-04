package eu.joel_rollny.game_service.mappers;

import eu.joel_rollny.game_service.domain.Company;
import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.repositories.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class GameMapper {
    private final String coversUrl;
    private final CompanyRepository companyRepository;

    @Autowired
    public GameMapper(@Value("${covers.url}") String coversUrl, CompanyRepository companyRepository) {
        this.coversUrl = coversUrl;
        this.companyRepository = companyRepository;
    }

    public GameDTO map(Game game) {
        return new GameDTO(
                Optional.of(game.getId()),
                game.getTitle(),
                game.getPlayers(),
                game.getPublisher().getName(),
                game.getDeveloper().getName(),
                coversUrl + game.getCover(),
                game.getDescription(),
                game.hasRom(),
                game.getCategory(),
                game.getReleaseDate()
        );
    }

    /**
     * The isNew boolean is true if the GameDTO is for a newly created game that does not
     * exist yet in the database, and false if the game exists in the database and is therefore
     * updated. The game has an ID if it already exists.
     */
    public Game map(GameDTO game, boolean isNew) {
        Game mappedGame = new Game();
        if (!isNew) {
            mappedGame.setId(game.getId());     // Only add ID for games that already exists
        }
        mappedGame.setDescription(game.getDescription());
        Company publisher = companyRepository.findByName(game.getPublisher());
        mappedGame.setPublisher(publisher);
        Company developer = companyRepository.findByName(game.getDeveloper());
        mappedGame.setDeveloper(developer);
        mappedGame.setPlayers(game.getPlayers());
        mappedGame.setTitle(game.getTitle());
        mappedGame.setCategory(game.getCategory());
        mappedGame.setCover(game.getCover());
        mappedGame.setRom(game.hasRom());
        mappedGame.setReleaseDate(game.getReleaseDate());

        return mappedGame;
    }
}
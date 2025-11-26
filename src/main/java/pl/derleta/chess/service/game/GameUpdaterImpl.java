package pl.derleta.chess.service.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.repository.game.GameRepository;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating game entities.
 * This class provides methods to save and persist game entities
 * and collections of game entities to the repository.
 */
@Service
@RequiredArgsConstructor
public class GameUpdaterImpl implements GameUpdater {

    // Repository for managing GameEntity persistence
    @NonNull
    private final GameRepository repository;

    // Mapper for converting between GameEntity and Game models
    @NonNull
    private final GameMapper mapper;

    /**
     * Saves a single GameEntity to the repository.
     *
     * @param data the GameEntity to save; must not be null
     * @return the saved entity mapped to a Game model
     * @throws NullPointerException if the provided entity is null
     */
    @Override
    public Game save(final GameEntity data) {
        if (data == null) {
            throw new NullPointerException("GameEntity cannot be null");
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameEntity objects to the repository.
     *
     * @param data the collection of GameEntity objects to save; must not be null
     * @return a list of saved entities mapped to Game models
     * @throws NullPointerException if the provided collection is null
     */
    @Override
    public List<Game> saveAll(final Collection<GameEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of GameEntity cannot be null");
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}

package pl.derleta.chess.service.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.GameScoreEntity;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.mapper.game.GameScoreMapper;
import pl.derleta.chess.repository.game.GameScoreRepository;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating and saving GameScore entities.
 * This class provides methods to save a single entity or a collection of entities
 * and map them to their corresponding model representation.
 */
@Service
@RequiredArgsConstructor
public class GameScoreUpdaterImpl implements GameScoreUpdater {

    /**
     * Repository for performing CRUD operations on GameScore entities.
     */
    @NonNull
    private final GameScoreRepository repository;

    /**
     * Mapper for converting between GameScoreEntity and GameScore models.
     */
    @NonNull
    private final GameScoreMapper mapper;

    /**
     * Saves a single GameScoreEntity to the repository and maps it to a model.
     *
     * @param data the GameScoreEntity to save; must not be null.
     * @return the mapped GameScore model.
     * @throws NullPointerException if the provided entity is null.
     */
    @Override
    public GameScore save(final GameScoreEntity data) {
        if (data == null) {
            throw new NullPointerException("GameEntity cannot be null");
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameScoreEntity objects to the repository and maps them to models.
     *
     * @param data the collection of GameScoreEntity objects to save; must not be null.
     * @return a list of mapped GameScore models.
     * @throws NullPointerException if the provided collection is null.
     */
    @Override
    public List<GameScore> saveAll(final Collection<GameScoreEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of GameEntity cannot be null");
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }
}

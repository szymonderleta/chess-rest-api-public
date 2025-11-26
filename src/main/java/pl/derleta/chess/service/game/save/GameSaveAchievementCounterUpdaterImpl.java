package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementCounterMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementCounterRepository;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating game save achievement counters.
 * This class provides methods to save and persist achievement counter entities
 * associated with a specific game save.
 */
@Service
@RequiredArgsConstructor
public class GameSaveAchievementCounterUpdaterImpl implements GameSaveAchievementCounterUpdater {

    // Repository for managing GameSaveAchievementCounterEntity persistence
    @NonNull
    private final GameSaveAchievementCounterRepository repository;

    // Mapper for converting between GameSaveAchievementCounterEntity and GameSaveAchievementCounter models
    @NonNull
    private final GameSaveAchievementCounterMapper mapper;

    /**
     * Saves a single GameSaveAchievementCounterEntity to the repository.
     *
     * @param data the GameSaveAchievementCounterEntity to save
     * @return the saved entity mapped to a GameSaveAchievementCounter model
     * @throws NullPointerException if the provided entity is null
     */
    @Override
    public GameSaveAchievementCounter save(final GameSaveAchievementCounterEntity data) {
        if (data == null) {
            throw new NullPointerException("GameSaveAchievementCounterEntity cannot be null");
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameSaveAchievementCounterEntity objects to the repository.
     *
     * @param data the collection of GameSaveAchievementCounterEntity objects to save
     * @return a list of saved entities mapped to GameSaveAchievementCounter models
     * @throws NullPointerException if the provided collection is null
     */
    @Override
    public List<GameSaveAchievementCounter> saveAll(final Collection<GameSaveAchievementCounterEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of GameSaveAchievementCounterEntity cannot be null");
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}

package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.mapper.game.save.GameSaveStepMapper;
import pl.derleta.chess.repository.game.save.GameSaveStepRepository;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating and saving game save steps.
 * This class provides methods to save a single game save step entity
 * or a collection of game save step entities.
 */
@Service
@RequiredArgsConstructor
public class GameSaveStepUpdaterImpl implements GameSaveStepUpdater {

    /**
     * Repository for performing database operations on GameSaveStep entities.
     */
    @NonNull
    private final GameSaveStepRepository repository;

    /**
     * Mapper for converting between GameSaveStepEntity and GameSaveStep models.
     */
    @NonNull
    private final GameSaveStepMapper mapper;

    /**
     * Saves a single GameSaveStepEntity to the database and maps it to a GameSaveStep model.
     *
     * @param data the GameSaveStepEntity to save; must not be null
     * @return the saved GameSaveStep model
     * @throws NullPointerException if the provided data is null
     */
    @Override
    public GameSaveStep save(final GameSaveStepEntity data) {
        if (data == null) {
            throw new NullPointerException("GameSaveMedalEntity cannot be null");
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameSaveStepEntity objects to the database and maps them to a list of GameSaveStep models.
     *
     * @param data the collection of GameSaveStepEntity objects to save; must not be null
     * @return a list of saved GameSaveStep models
     * @throws NullPointerException if the provided collection is null
     */
    @Override
    public List<GameSaveStep> saveAll(final Collection<GameSaveStepEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of GameSaveMedalEntity cannot be null");
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}

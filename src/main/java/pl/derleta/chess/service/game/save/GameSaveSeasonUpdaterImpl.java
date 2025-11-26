package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSaveSeasonRepository;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating and saving game save season data.
 * This class provides methods for saving single or multiple GameSaveSeason entities.
 */
@Service
@RequiredArgsConstructor
public class GameSaveSeasonUpdaterImpl implements GameSaveSeasonUpdater {

    /**
     * Repository for accessing and managing GameSaveSeason entities.
     */
    @NonNull
    private final GameSaveSeasonRepository repository;

    /**
     * Mapper for converting between GameSaveSeason entities and models.
     */
    @NonNull
    private final GameSaveSeasonMapper mapper;

    /**
     * Saves a single GameSaveSeason entity to the repository.
     * Converts the saved entity to its model representation.
     *
     * @param data the GameSaveSeasonEntity to save
     * @return the saved GameSaveSeason model
     */
    @Override
    public GameSaveSeason save(final GameSaveSeasonEntity data) {
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameSaveSeason entities to the repository.
     * Converts the saved entities to their model representations.
     *
     * @param data the collection of GameSaveSeasonEntity objects to save
     * @return a list of saved GameSaveSeason models
     */
    @Override
    public List<GameSaveSeason> saveAll(final Collection<GameSaveSeasonEntity> data) {
        return repository.saveAll(data).stream()
                .map(mapper::toModel)
                .toList();
    }

}

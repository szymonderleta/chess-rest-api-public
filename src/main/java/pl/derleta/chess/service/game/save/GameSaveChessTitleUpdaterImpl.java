
package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveChessTitleEntity;
import pl.derleta.chess.domain.entity.temp.TempChessTitleEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveChessTitle;
import pl.derleta.chess.mapper.game.save.GameSaveChessTitleMapper;
import pl.derleta.chess.repository.game.save.GameSaveChessTitleRepository;
import pl.derleta.chess.repository.temp.TempChessTitleRepository;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.List;
import java.util.UUID;


/**
 * Service implementation for updating chess titles in game saves.
 * This class provides methods to create and save chess title entities
 * associated with a specific game save.
 */
@Service
@RequiredArgsConstructor
public class GameSaveChessTitleUpdaterImpl implements GameSaveChessTitleUpdater {

    // Repository for managing GameSaveChessTitleEntity persistence
    @NonNull
    private final GameSaveChessTitleRepository repository;
    // Mapper for converting between GameSaveChessTitleEntity and GameSaveChessTitle models
    @NonNull
    private final GameSaveChessTitleMapper mapper;
    // Repository for accessing temporary chess title data
    @NonNull
    private final TempChessTitleRepository tempChessTitleRepository;

    /**
     * Creates and saves chess title entities for a specific game save.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return true if the entities were successfully saved, false otherwise
     */
    @Override
    public boolean create(final UUID gameSaveId) {
        var tempTitles = tempChessTitleRepository.findAll();
        var entities = createGameSaveChessTitleEntities(gameSaveId, tempTitles);
        var savedEntities = repository.saveAll(entities);
        return !savedEntities.isEmpty();
    }

    /**
     * Creates a list of GameSaveChessTitleEntity objects based on temporary chess titles.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param tempTitles the list of temporary chess title entities
     * @return a list of GameSaveChessTitleEntity objects
     */
    private List<GameSaveChessTitleEntity> createGameSaveChessTitleEntities(final UUID gameSaveId,
                                                                            final List<TempChessTitleEntity> tempTitles) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return tempTitles.stream()
                .map(temp -> {
                    GameSaveChessTitleEntity entity = new GameSaveChessTitleEntity();
                    entity.setId(temp.getId());
                    entity.setGameSaveId(gameSaveId);
                    entity.setPlayerId(temp.getPlayerId());
                    entity.setChessTitle(temp.getChessTitle());
                    entity.setCreatedAt(now);
                    entity.setUpdatedAt(now);
                    return entity;
                })
                .toList();
    }

    /**
     * Saves a single GameSaveChessTitleEntity to the repository.
     *
     * @param data the GameSaveChessTitleEntity to save
     * @return the saved entity mapped to a GameSaveChessTitle model
     * @throws NullPointerException if the provided entity is null
     */
    @Override
    public GameSaveChessTitle save(GameSaveChessTitleEntity data) {
        if (data == null) {
            throw new NullPointerException("GameSaveChessTitleEntity cannot be null");
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameSaveChessTitleEntity objects to the repository.
     *
     * @param data the collection of GameSaveChessTitleEntity objects to save
     * @return a list of saved entities mapped to GameSaveChessTitle models
     * @throws NullPointerException if the provided collection is null
     */
    @Override
    public List<GameSaveChessTitle> saveAll(Collection<GameSaveChessTitleEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of GameSaveChessTitleEntity cannot be null");
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}

package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementCounterMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementCounterRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_ACHIEVEMENT_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


/**
 * Service implementation for providing game save achievement counters.
 * This class provides methods to retrieve achievement counter entities
 * associated with a specific game save.
 */
@Service
@RequiredArgsConstructor
public class GameSaveAchievementCounterProviderImpl implements GameSaveAchievementCounterProvider {

    // Repository for managing GameSaveAchievementCounterEntity persistence
    @NonNull
    private final GameSaveAchievementCounterRepository repository;

    // Mapper for converting between GameSaveAchievementCounterEntity and GameSaveAchievementCounter models
    @NonNull
    private final GameSaveAchievementCounterMapper mapper;

    /**
     * Retrieves a list of achievement counters for a specific game save.
     * The method validates the provided game save ID, retrieves the entities
     * from the repository, and maps them to domain models.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @return a list of achievement counters for the specified game save
     * @throws IllegalArgumentException if the gameSaveId is null
     */
    @Override
    public List<GameSaveAchievementCounter> findByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var entities = repository.findByGameSaveId(gameSaveId);
        return entities.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a specific achievement counter for a game save and achievement ID.
     * The method validates the provided game save ID and achievement ID, retrieves
     * the entity from the repository, and maps it to a domain model.
     *
     * @param gameSaveId    the unique identifier of the game save; must not be null
     * @param achievementId the unique identifier of the achievement; must not be null
     * @return the achievement counter for the specified game save and achievement ID,
     * or null if no matching record is found
     * @throws IllegalArgumentException if either gameSaveId or achievementId is null
     */
    @Override
    public GameSaveAchievementCounter findByGameSaveIdAndAchievementId(final UUID gameSaveId, final Integer achievementId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        ParameterValidator.validateQueryParameter(achievementId, NULL_ACHIEVEMENT_ID);
        return repository.findByGameSaveIdAndTypeId(gameSaveId, achievementId)
                .map(mapper::toModel)
                .orElse(null);
    }

}
